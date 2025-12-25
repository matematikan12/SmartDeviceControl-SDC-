package com.sdc.server.corba.impl;

import com.sdc.common.dto.*;
import com.sdc.server.corba.ExecuteScenarioComponent;
import com.sdc.server.dao.CommandDao;
import com.sdc.server.dao.DeviceDao;
import com.sdc.server.model.Command;
import com.sdc.server.model.Device;
import com.sdc.server.mq.CommandQueue;
import com.sdc.server.mq.IdGenerator;
import com.sdc.server.tx.TransactionManager;

import java.util.UUID;

public class ExecuteScenarioImpl implements ExecuteScenarioComponent {
    private final TransactionManager tx;
    private final DeviceDao deviceDao;
    private final CommandDao commandDao;
    private final CommandQueue queue;
    private final IdGenerator cmdIdGen;

    public ExecuteScenarioImpl(TransactionManager tx,
                              DeviceDao deviceDao,
                              CommandDao commandDao,
                              CommandQueue queue,
                              IdGenerator cmdIdGen) {
        this.tx = tx;
        this.deviceDao = deviceDao;
        this.commandDao = commandDao;
        this.queue = queue;
        this.cmdIdGen = cmdIdGen;
    }

    @Override
    public ExecuteScenarioResponse execute(ExecuteScenarioRequest req) {
        ExecuteScenarioResponse resp = new ExecuteScenarioResponse();
        String runId = "SCN-" + UUID.randomUUID();
        long now = System.currentTimeMillis();

        int accepted = 0;
        int failed = 0;

        try {
            tx.begin();
            if (req.targetDeviceIds == null || req.targetDeviceIds.length == 0) {
                tx.commit();
                resp.scenarioRunId = runId;
                resp.accepted = false;
                resp.acceptedCount = 0;
                resp.failedCount = 0;
                resp.error = ErrorInfo.of("BAD_REQUEST", "targetDeviceIds is empty");
                return resp;
            }

            // Demo scenario logic: for scenario "NightMode" set custom payload
            String cmdType = "CUSTOM";
            String payload = "scenario=" + (req.scenarioName == null ? "Unnamed" : req.scenarioName);

            for (int deviceId : req.targetDeviceIds) {
                Device d = deviceDao.findById(deviceId);
                if (d == null) {
                    failed++;
                    continue;
                }

                Command c = new Command();
                c.commandId = cmdIdGen.nextId();
                c.deviceId = deviceId;
                c.commandType = cmdType;
                c.payload = payload;
                c.status = "QUEUED";
                c.createdAt = now;
                c.createdBy = "demo";
                c.correlationId = req.correlationId;
                c.replyToAddress = req.replyToAddress;
                c.lastUpdatedAt = now;

                commandDao.insert(c);
                accepted++;
                // enqueue after tx commit (but collect by re-enqueue later) - for simplicity enqueue now; DB is authoritative anyway
                queue.enqueue(c);
            }

            tx.commit();

            resp.scenarioRunId = runId;
            resp.accepted = true;
            resp.acceptedCount = accepted;
            resp.failedCount = failed;
            resp.error = ErrorInfo.none();
            return resp;
        } catch (Exception e) {
            tx.rollbackQuietly();
            resp.scenarioRunId = runId;
            resp.accepted = false;
            resp.acceptedCount = accepted;
            resp.failedCount = failed;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}