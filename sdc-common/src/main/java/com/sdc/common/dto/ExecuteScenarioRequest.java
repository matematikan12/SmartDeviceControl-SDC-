package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ExecuteScenarioRequest")
public class ExecuteScenarioRequest {
    public String scenarioName;
    public int[] targetDeviceIds;
    public String correlationId;
    public String replyToAddress;
}