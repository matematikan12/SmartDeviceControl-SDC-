package com.sdc.server.corba;

import com.sdc.common.dto.GetCommandResultRequest;
import com.sdc.common.dto.GetCommandResultResponse;

public interface GetCommandResultComponent {
    GetCommandResultResponse execute(GetCommandResultRequest req);
}