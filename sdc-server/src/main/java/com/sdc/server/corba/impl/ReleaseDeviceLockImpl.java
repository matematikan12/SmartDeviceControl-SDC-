package com.sdc.server.corba.impl;

import com.sdc.common.dto.ErrorInfo;
import com.sdc.common.dto.ReleaseLockRequest;
import com.sdc.common.dto.ReleaseLockResponse;
import com.sdc.server.corba.ReleaseDeviceLockComponent;
import com.sdc.server.dao.LockDao;
import com.sdc.server.tx.TransactionManager;

public class ReleaseDeviceLockImpl implements ReleaseDeviceLockComponent {
    private final TransactionManager tx;
    private final LockDao lockDao;

    public ReleaseDeviceLockImpl(TransactionManager tx, LockDao lockDao) {
        this.tx = tx;
        this.lockDao = lockDao;
    }

    @Override
    public ReleaseLockResponse execute(ReleaseLockRequest req) {
        ReleaseLockResponse resp = new ReleaseLockResponse();
        try {
            tx.begin();
            boolean deleted = lockDao.deleteByToken(req.lockToken);
            tx.commit();
            resp.released = deleted;
            resp.error = deleted ? ErrorInfo.none() : ErrorInfo.of("NOT_FOUND", "Lock token not found");
            return resp;
        } catch (Exception e) {
            tx.rollbackQuietly();
            resp.released = false;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}