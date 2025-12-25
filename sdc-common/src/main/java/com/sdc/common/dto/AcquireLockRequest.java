package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AcquireLockRequest")
public class AcquireLockRequest {
    public int deviceId;
    public String clientId;
    public long requestedTtlMs;
    public String correlationId;
    public String replyToAddress;
}