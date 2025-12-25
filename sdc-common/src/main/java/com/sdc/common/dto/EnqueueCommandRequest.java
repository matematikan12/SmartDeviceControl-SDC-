package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EnqueueCommandRequest")
public class EnqueueCommandRequest {
    public int deviceId;
    public String lockToken; // optional
    public String commandType; // e.g. ON/OFF/SET_MODE
    public String payload; // free-form (demo)
    public String correlationId;
    public String replyToAddress;
}