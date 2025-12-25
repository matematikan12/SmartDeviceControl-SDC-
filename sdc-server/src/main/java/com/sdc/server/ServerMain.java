package com.sdc.server;

import com.sdc.server.corba.*;
import com.sdc.server.corba.impl.*;
import com.sdc.server.dao.*;
import com.sdc.server.mq.*;
import com.sdc.server.soap.SmartDeviceControlServiceImpl;
import com.sdc.server.tx.*;
import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerMain {
    private static final Logger log = LoggerFactory.getLogger(ServerMain.class);

    public static void main(String[] args) {
        // 1) DB
        String jdbcUrl = "jdbc:h2:file:./sdc-server/target/sdcdb;AUTO_SERVER=TRUE;MODE=PostgreSQL";
        Db db = new Db(jdbcUrl);
        TransactionManager tx = new TransactionManager(db);

        // 2) DAO
        DeviceDao deviceDao = new DeviceDao(tx);
        CommandDao commandDao = new CommandDao(tx);
        CommandResultDao resultDao = new CommandResultDao(tx);
        LockDao lockDao = new LockDao(tx);

        // 3) Bootstrap DB schema + seed
        new DbBootstrap(tx).init();

        // 4) MQ
        CommandQueue queue = new CommandQueue();
        IdGenerator cmdIdGen = new IdGenerator(1000);
        IdGenerator lockIdGen = new IdGenerator(2000);
        IdGenerator resultIdGen = new IdGenerator(3000);

        // 5) "CORBA-like" components (one business operation = one component)
        AcquireDeviceLockComponent acquireLock = new AcquireDeviceLockImpl(tx, lockDao, lockIdGen);
        ReleaseDeviceLockComponent releaseLock = new ReleaseDeviceLockImpl(tx, lockDao);
        EnqueueDeviceCommandComponent enqueueCommand = new EnqueueDeviceCommandImpl(tx, deviceDao, commandDao, lockDao, queue, cmdIdGen);
        GetDeviceStateComponent getDeviceState = new GetDeviceStateImpl(tx, deviceDao);
        GetCommandStatusComponent getCommandStatus = new GetCommandStatusImpl(tx, commandDao);
        GetCommandResultComponent getCommandResult = new GetCommandResultImpl(tx, commandDao, resultDao);
        ExecuteScenarioComponent executeScenario = new ExecuteScenarioImpl(tx, deviceDao, commandDao, queue, cmdIdGen);

        // 6) Start MQ worker(s) (scale by creating more threads)
        Thread worker1 = new Thread(new CommandExecutorWorker(queue, tx, commandDao, resultDao, deviceDao, resultIdGen), "cmd-worker-1");
        worker1.setDaemon(true);
        worker1.start();

        // 7) SOAP Endpoint
        String url = "http://localhost:8080/sdc";
        SmartDeviceControlServiceImpl service = new SmartDeviceControlServiceImpl(
                acquireLock, releaseLock, enqueueCommand, getDeviceState, getCommandStatus, getCommandResult, executeScenario
        );

        Endpoint ep = Endpoint.publish(url, service);

        log.info("SDC Server started.");
        log.info("SOAP endpoint: {}", url);
        log.info("WSDL: {}?wsdl", url);
        log.info("Press Ctrl+C to stop.");
    }
}