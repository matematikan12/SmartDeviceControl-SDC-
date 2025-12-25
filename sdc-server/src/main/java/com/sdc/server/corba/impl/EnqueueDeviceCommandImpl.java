package com.sdc.server.corba.impl;

import com.sdc.common.dto.EnqueueCommandRequest;
import com.sdc.common.dto.EnqueueCommandResponse;
import com.sdc.common.dto.ErrorInfo;
import com.sdc.server.corba.EnqueueDeviceCommandComponent;
import com.sdc.server.dao.CommandDao;
import com.sdc.server.dao.DeviceDao;
import com.sdc.server.dao.LockDao;
import com.sdc.server.model.Command;
import com.sdc.server.model.Device;
import com.sdc.server.model.LockLease;
import com.sdc.server.mq.CommandQueue;
import com.sdc.server.mq.IdGenerator;
import com.sdc.server.tx.TransactionManager;

public class EnqueueDeviceCommandImpl implements EnqueueDeviceCommandComponent {
    private final TransactionManager tx;
    private final DeviceDao deviceDao;
    private final CommandDao commandDao;
    private final LockDao lockDao;
    private final CommandQueue queue;
    private final IdGenerator cmdIdGen;

    public EnqueueDeviceCommandImpl(TransactionManager tx,
                                    DeviceDao deviceDao,
                                    CommandDao commandDao,
                                    LockDao lockDao,
                                    CommandQueue queue,
                                    IdGenerator cmdIdGen) {
        this.tx = tx;
        this.deviceDao = deviceDao;
        this.commandDao = commandDao;
        this.lockDao = lockDao;
        this.queue = queue;
        this.cmdIdGen = cmdIdGen;
    }

    @Override
    public EnqueueCommandResponse execute(EnqueueCommandRequest req) {
        EnqueueCommandResponse resp = new EnqueueCommandResponse();
        long now = System.currentTimeMillis();

        try {
            tx.begin();

            Device d = deviceDao.findById(req.deviceId);
            if (d == null) {
                tx.commit();
                resp.queued = false;
                resp.commandId = 0;
                resp.error = ErrorInfo.of("NOT_FOUND", "Device not found: " + req.deviceId);
                return resp;
            }

            // If lockToken provided: validate it is still valid for this device
            if (req.lockToken != null && !req.lockToken.isBlank()) {
                LockLease l = lockDao.findValidDeviceLock(req.deviceId, now);
                if (l == null || !req.lockToken.equals(l.lockToken)) {
                    tx.commit();
                    resp.queued = false;
                    resp.commandId = 0;
                    resp.error = ErrorInfo.of("LOCK_REQUIRED", "Valid lockToken required for this device");
                    return resp;
                }
            }

            Command c = new Command();
            c.commandId = cmdIdGen.nextId();
            c.deviceId = req.deviceId;
            c.commandType = req.commandType == null ? "CUSTOM" : req.commandType;
            c.payload = req.payload;
            c.status = "QUEUED";
            c.createdAt = now;
            c.createdBy = "demo";
            c.correlationId = req.correlationId;
            c.replyToAddress = req.replyToAddress;
            c.lastUpdatedAt = now;

            commandDao.insert(c);
            tx.commit();

            // put to MQ outside transaction to keep DB as source of truth
            queue.enqueue(c);

            resp.commandId = c.commandId;
            resp.queued = true;
            resp.error = ErrorInfo.none();
            return resp;
        } catch (Exception e) {
            tx.rollbackQuietly();
            resp.commandId = 0;
            resp.queued = false;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}