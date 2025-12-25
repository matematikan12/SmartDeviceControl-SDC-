package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ExecuteScenarioResponse")
public class ExecuteScenarioResponse {
    public String scenarioRunId;
    public boolean accepted;
    public int acceptedCount;
    public int failedCount;
    public ErrorInfo error;
}