package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetDeviceStateRequest")
public class GetDeviceStateRequest {
    public int deviceId;
    public String correlationId;
}