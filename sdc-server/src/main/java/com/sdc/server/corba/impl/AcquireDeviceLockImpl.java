package com.sdc.server.corba.impl;

import com.sdc.common.dto.AcquireLockRequest;
import com.sdc.common.dto.AcquireLockResponse;
import com.sdc.common.dto.ErrorInfo;
import com.sdc.server.corba.AcquireDeviceLockComponent;
import com.sdc.server.dao.LockDao;
import com.sdc.server.model.LockLease;
import com.sdc.server.mq.IdGenerator;
import com.sdc.server.tx.TransactionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class AcquireDeviceLockImpl implements AcquireDeviceLockComponent {
    private static final Logger log = LoggerFactory.getLogger(AcquireDeviceLockImpl.class);

    private final TransactionManager tx;
    private final LockDao lockDao;
    private final IdGenerator lockIdGen;

    public AcquireDeviceLockImpl(TransactionManager tx, LockDao lockDao, IdGenerator lockIdGen) {
        this.tx = tx;
        this.lockDao = lockDao;
        this.lockIdGen = lockIdGen;
    }

    @Override
    public AcquireLockResponse execute(AcquireLockRequest req) {
        AcquireLockResponse resp = new AcquireLockResponse();
        long now = System.currentTimeMillis();
        long ttl = Math.max(1_000, req.requestedTtlMs);
        long expires = now + ttl;

        try {
            tx.begin();
            LockLease existing = lockDao.findValidDeviceLock(req.deviceId, now);
            if (existing != null) {
                tx.commit();
                resp.lockGranted = false;
                resp.lockToken = "";
                resp.expiresAtEpochMs = existing.expiresAt;
                resp.error = ErrorInfo.of("LOCKED", "Device is locked by another session until " + existing.expiresAt);
                return resp;
            }

            LockLease l = new LockLease();
            l.lockId = lockIdGen.nextId();
            l.resourceType = "DEVICE";
            l.resourceId = String.valueOf(req.deviceId);
            l.ownerSessionId = req.clientId == null ? "unknown" : req.clientId;
            l.lockToken = "LOCK-" + UUID.randomUUID();
            l.expiresAt = expires;

            lockDao.insert(l);
            tx.commit();

            resp.lockGranted = true;
            resp.lockToken = l.lockToken;
            resp.expiresAtEpochMs = l.expiresAt;
            resp.error = ErrorInfo.none();
            log.info("Lock granted deviceId={} token={}", req.deviceId, l.lockToken);
            return resp;
        } catch (Exception e) {
            tx.rollbackQuietly();
            resp.lockGranted = false;
            resp.lockToken = "";
            resp.expiresAtEpochMs = 0;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}