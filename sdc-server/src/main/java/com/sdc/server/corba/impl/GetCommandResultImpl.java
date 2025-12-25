package com.sdc.server.corba.impl;

import com.sdc.common.dto.ErrorInfo;
import com.sdc.common.dto.GetCommandResultRequest;
import com.sdc.common.dto.GetCommandResultResponse;
import com.sdc.server.corba.GetCommandResultComponent;
import com.sdc.server.dao.CommandDao;
import com.sdc.server.dao.CommandResultDao;
import com.sdc.server.model.Command;
import com.sdc.server.model.CommandResult;
import com.sdc.server.tx.TransactionManager;

public class GetCommandResultImpl implements GetCommandResultComponent {
    private final TransactionManager tx;
    private final CommandDao commandDao;
    private final CommandResultDao resultDao;

    public GetCommandResultImpl(TransactionManager tx, CommandDao commandDao, CommandResultDao resultDao) {
        this.tx = tx;
        this.commandDao = commandDao;
        this.resultDao = resultDao;
    }

    @Override
    public GetCommandResultResponse execute(GetCommandResultRequest req) {
        GetCommandResultResponse resp = new GetCommandResultResponse();
        try {
            Command c = commandDao.findById(req.commandId);
            if (c == null) {
                resp.status = "UNKNOWN";
                resp.error = ErrorInfo.of("NOT_FOUND", "Command not found: " + req.commandId);
                return resp;
            }

            CommandResult r = resultDao.findByCommandId(req.commandId);
            resp.status = c.status;
            if (r == null) {
                resp.resultCode = "";
                resp.resultMessage = "";
                resp.deviceStateAfter = "";
                resp.executedAtEpochMs = 0;
                resp.error = ErrorInfo.none();
                return resp;
            }

            resp.resultCode = r.resultCode;
            resp.resultMessage = r.resultMessage;
            resp.deviceStateAfter = r.deviceStateAfter;
            resp.executedAtEpochMs = r.executedAt;
            resp.error = ErrorInfo.none();
            return resp;
        } catch (Exception e) {
            resp.status = "ERROR";
            resp.resultCode = "";
            resp.resultMessage = "";
            resp.deviceStateAfter = "";
            resp.executedAtEpochMs = 0;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}