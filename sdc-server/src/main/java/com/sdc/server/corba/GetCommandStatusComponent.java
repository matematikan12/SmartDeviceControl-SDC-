package com.sdc.server.corba;

import com.sdc.common.dto.GetCommandStatusRequest;
import com.sdc.common.dto.GetCommandStatusResponse;

public interface GetCommandStatusComponent {
    GetCommandStatusResponse execute(GetCommandStatusRequest req);
}