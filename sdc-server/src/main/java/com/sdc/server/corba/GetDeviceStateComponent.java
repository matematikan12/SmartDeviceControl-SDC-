package com.sdc.server.corba;

import com.sdc.common.dto.GetDeviceStateRequest;
import com.sdc.common.dto.GetDeviceStateResponse;

public interface GetDeviceStateComponent {
    GetDeviceStateResponse execute(GetDeviceStateRequest req);
}