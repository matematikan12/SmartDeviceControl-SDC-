package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCommandResultRequest")
public class GetCommandResultRequest {
    public int commandId;
    public String correlationId;
}