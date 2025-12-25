package com.sdc.server.corba;

import com.sdc.common.dto.AcquireLockRequest;
import com.sdc.common.dto.AcquireLockResponse;

public interface AcquireDeviceLockComponent {
    AcquireLockResponse execute(AcquireLockRequest req);
}