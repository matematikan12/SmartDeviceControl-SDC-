package com.sdc.common.dto;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService(name = "CommandResultCallbackPort", targetNamespace = "http://sdc.com/callback")
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL, parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
@XmlSeeAlso({CallbackCommandResultRequest.class, CallbackCommandResultResponse.class})
public interface CommandResultCallbackPort {
    @WebMethod CallbackCommandResultResponse callbackCommandResult(CallbackCommandResultRequest request);
}