package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EnqueueCommandResponse")
public class EnqueueCommandResponse {
    public int commandId;
    public boolean queued;
    public ErrorInfo error;
}