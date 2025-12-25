package com.sdc.server.corba;

import com.sdc.common.dto.ExecuteScenarioRequest;
import com.sdc.common.dto.ExecuteScenarioResponse;

public interface ExecuteScenarioComponent {
    ExecuteScenarioResponse execute(ExecuteScenarioRequest req);
}