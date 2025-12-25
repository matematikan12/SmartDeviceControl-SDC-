package com.sdc.common.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ErrorInfo")
public class ErrorInfo {
    public String errorCode;
    public String errorMessage;

    public static ErrorInfo none() {
        ErrorInfo e = new ErrorInfo();
        e.errorCode = "0";
        e.errorMessage = "";
        return e;
    }

    public static ErrorInfo of(String code, String msg) {
        ErrorInfo e = new ErrorInfo();
        e.errorCode = code;
        e.errorMessage = msg;
        return e;
    }
}