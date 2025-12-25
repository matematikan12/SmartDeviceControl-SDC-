package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCommandStatusResponse")
public class GetCommandStatusResponse {
    public String status;
    public long lastUpdatedAtEpochMs;
    public ErrorInfo error;
}