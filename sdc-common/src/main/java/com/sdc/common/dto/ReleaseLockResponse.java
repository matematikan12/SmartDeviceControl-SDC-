package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReleaseLockResponse")
public class ReleaseLockResponse {
    public boolean released;
    public ErrorInfo error;
}