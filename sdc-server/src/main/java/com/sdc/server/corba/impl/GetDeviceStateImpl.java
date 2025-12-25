package com.sdc.server.corba.impl;

import com.sdc.common.dto.ErrorInfo;
import com.sdc.common.dto.GetDeviceStateRequest;
import com.sdc.common.dto.GetDeviceStateResponse;
import com.sdc.server.corba.GetDeviceStateComponent;
import com.sdc.server.dao.DeviceDao;
import com.sdc.server.model.Device;
import com.sdc.server.tx.TransactionManager;

public class GetDeviceStateImpl implements GetDeviceStateComponent {
    private final TransactionManager tx;
    private final DeviceDao deviceDao;

    public GetDeviceStateImpl(TransactionManager tx, DeviceDao deviceDao) {
        this.tx = tx;
        this.deviceDao = deviceDao;
    }

    @Override
    public GetDeviceStateResponse execute(GetDeviceStateRequest req) {
        GetDeviceStateResponse resp = new GetDeviceStateResponse();
        try {
            Device d = deviceDao.findById(req.deviceId);
            if (d == null) {
                resp.currentState = "";
                resp.lastSeenAtEpochMs = 0;
                resp.error = ErrorInfo.of("NOT_FOUND", "Device not found: " + req.deviceId);
                return resp;
            }
            resp.currentState = d.lastState;
            resp.lastSeenAtEpochMs = d.lastSeenAt;
            resp.error = ErrorInfo.none();
            return resp;
        } catch (Exception e) {
            resp.currentState = "";
            resp.lastSeenAtEpochMs = 0;
            resp.error = ErrorInfo.of("ERR", e.toString());
            return resp;
        }
    }
}