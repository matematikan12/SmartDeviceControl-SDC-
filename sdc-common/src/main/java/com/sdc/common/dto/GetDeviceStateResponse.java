package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetDeviceStateResponse")
public class GetDeviceStateResponse {
    public String currentState;
    public long lastSeenAtEpochMs;
    public ErrorInfo error;
}