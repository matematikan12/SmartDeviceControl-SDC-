package com.sdc.common.dto;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCommandResultResponse")
public class GetCommandResultResponse {
    public String status;
    public String resultCode;
    public String resultMessage;
    public String deviceStateAfter;
    public long executedAtEpochMs;
    public ErrorInfo error;
}