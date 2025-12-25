package com.sdc.server.corba.impl;

import com.sdc.common.dto.ErrorInfo;
import com.sdc.common.dto.GetCommandStatusRequest;
import com.sdc.common.dto.GetCommandStatusResponse;
import com.sdc.server.corba.GetCommandStatusComponent;
import com.sdc.server.dao.CommandDao;
import com.sdc.server.model.Command;
import com.sdc.server.tx.TransactionManager;

public class GetCommandStatusImpl implements GetCommandStatusComponent {
    private final TransactionManager tx;
    private final CommandDao commandDao;

    public GetCommandStatusImpl(TransactionManager tx, CommandDao commandDao) {
        this.tx = tx;
        this.commandDao = commandDao;
    }

    @Override
    public GetCommandStatusResponse execute(GetCommandStatusRequest req) {
        GetCommandStatusResponse resp = new GetCommandStatusResponse();
        try {
            Command c = commandDao.findById(req.commandId);
            if (c == null) {
                resp.status = "UNKNOWN";
                resp.lastUpdatedAtEpochMs = 0;
                resp.error = ErrorInfo.of("NOT_FOUND", "Command not found: " + req.commandId);
                return resp;
            }
            resp.status = c.status;
            resp.lastUpdatedAtEpochMs = c.lastUpdatedAt;
            resp.error = ErrorInfo.none();
            return resp;
        } catch (Exception e) {
            resp.status = "ERROR";
            resp.lastUpdatedAtEpochMs = 0;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}