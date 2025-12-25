package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCommandStatusRequest")
public class GetCommandStatusRequest {
    public int commandId;
    public String correlationId;
}