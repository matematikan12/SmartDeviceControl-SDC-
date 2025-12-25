package com.sdc.server.mq;

import com.sdc.common.dto.*;
import com.sdc.server.dao.CommandDao;
import com.sdc.server.dao.CommandResultDao;
import com.sdc.server.dao.DeviceDao;
import com.sdc.server.model.Command;
import com.sdc.server.model.CommandResult;
import com.sdc.server.model.Device;
import com.sdc.server.tx.TransactionManager;
import jakarta.xml.ws.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.namespace.QName;
import java.net.URL;

public class CommandExecutorWorker implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(CommandExecutorWorker.class);

    private final CommandQueue queue;
    private final TransactionManager tx;
    private final CommandDao commandDao;
    private final CommandResultDao resultDao;
    private final DeviceDao deviceDao;
    private final IdGenerator resultIdGen;

    public CommandExecutorWorker(CommandQueue queue,
                                 TransactionManager tx,
                                 CommandDao commandDao,
                                 CommandResultDao resultDao,
                                 DeviceDao deviceDao,
                                 IdGenerator resultIdGen) {
        this.queue = queue;
        this.tx = tx;
        this.commandDao = commandDao;
        this.resultDao = resultDao;
        this.deviceDao = deviceDao;
        this.resultIdGen = resultIdGen;
    }

    @Override
    public void run() {
        log.info("CommandExecutorWorker started.");

        while (true) {
            try {
                Command cmd = queue.take();
                process(cmd);
            } catch (Exception e) {
                log.error("Worker loop error", e);
            }
        }
    }

    private void process(Command cmd) {
        long now = System.currentTimeMillis();

        try {
            tx.begin();

            commandDao.updateStatus(cmd.commandId, "IN_PROGRESS", now);

            Device device = deviceDao.findById(cmd.deviceId);
            if (device == null) {
                throw new IllegalStateException("Device not found: " + cmd.deviceId);
            }

            // ---- DEMO execution logic ----
            String newState;
            if ("ON".equalsIgnoreCase(cmd.commandType)) {
                newState = "POWER=ON";
            } else if ("OFF".equalsIgnoreCase(cmd.commandType)) {
                newState = "POWER=OFF";
            } else {
                newState = "CUSTOM:" + (cmd.payload == null ? "" : cmd.payload);
            }

            deviceDao.updateState(cmd.deviceId, newState, now);

            CommandResult result = new CommandResult();
            result.resultId = resultIdGen.nextId();
            result.commandId = cmd.commandId;
            result.executedAt = now;
            result.resultCode = "OK";
            result.resultMessage = "Executed successfully";
            result.deviceStateAfter = newState;

            resultDao.insert(result);
            commandDao.updateStatus(cmd.commandId, "DONE", now);

            tx.commit();

            log.info("[MQ] executed commandId={} DONE", cmd.commandId);

            // ---- CALLBACK ----
            if (cmd.replyToAddress != null && cmd.replyToAddress.startsWith("http")) {
                sendCallback(cmd, result);
            }

        } catch (Exception e) {
            tx.rollbackQuietly();
            log.error("[MQ] execution failed for commandId=" + cmd.commandId, e);
        }
    }

    private void sendCallback(Command cmd, CommandResult result) {
        try {
            URL wsdl = new URL(cmd.replyToAddress + "?wsdl");
            QName serviceName = new QName("http://sdc.com/callback", "CommandResultCallbackService");

            Service service = Service.create(wsdl, serviceName);
            CommandResultCallbackPort port =
                    service.getPort(CommandResultCallbackPort.class);

            CallbackCommandResultRequest req = new CallbackCommandResultRequest();
            req.commandId = cmd.commandId;
            req.correlationId = cmd.correlationId;
            req.status = "DONE";
            req.resultCode = result.resultCode;
            req.resultMessage = result.resultMessage;
            req.deviceStateAfter = result.deviceStateAfter;
            req.executedAtEpochMs = result.executedAt;

            port.callbackCommandResult(req);

            log.info("[CALLBACK] sent for commandId={} to {}", cmd.commandId, cmd.replyToAddress);

        } catch (Exception e) {
            log.warn("[CALLBACK] failed for commandId=" + cmd.commandId, e);
        }
    }
}
