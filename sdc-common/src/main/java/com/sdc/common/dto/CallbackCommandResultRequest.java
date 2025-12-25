package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CallbackCommandResultRequest")
public class CallbackCommandResultRequest {
    public int commandId;
    public String correlationId;
    public String status;
    public String resultCode;
    public String resultMessage;
    public String deviceStateAfter;
    public long executedAtEpochMs;
}