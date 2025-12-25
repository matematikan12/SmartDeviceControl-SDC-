package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReleaseLockRequest")
public class ReleaseLockRequest {
    public int deviceId;
    public String lockToken;
    public String correlationId;
}