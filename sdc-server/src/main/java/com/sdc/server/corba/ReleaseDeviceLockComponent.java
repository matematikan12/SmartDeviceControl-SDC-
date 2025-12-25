package com.sdc.server.corba;

import com.sdc.common.dto.ReleaseLockRequest;
import com.sdc.common.dto.ReleaseLockResponse;

public interface ReleaseDeviceLockComponent {
    ReleaseLockResponse execute(ReleaseLockRequest req);
}