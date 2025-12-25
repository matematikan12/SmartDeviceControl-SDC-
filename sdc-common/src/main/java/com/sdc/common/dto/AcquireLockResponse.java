package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AcquireLockResponse")
public class AcquireLockResponse {
    public boolean lockGranted;
    public String lockToken;
    public long expiresAtEpochMs;
    public ErrorInfo error;
}