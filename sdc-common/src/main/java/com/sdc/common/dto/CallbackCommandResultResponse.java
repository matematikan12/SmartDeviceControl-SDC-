package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CallbackCommandResultResponse")
public class CallbackCommandResultResponse {
    public boolean ack;
}