package com.sdc.server.corba;

import com.sdc.common.dto.EnqueueCommandRequest;
import com.sdc.common.dto.EnqueueCommandResponse;

public interface EnqueueDeviceCommandComponent {
    EnqueueCommandResponse execute(EnqueueCommandRequest req);
}