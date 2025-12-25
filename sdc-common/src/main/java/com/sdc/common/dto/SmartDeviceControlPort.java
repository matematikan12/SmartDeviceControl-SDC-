package com.sdc.common.dto;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService(
        name = "SmartDeviceControlPort",
        targetNamespace = "http://sdc.com/ws"
)
@SOAPBinding(
        style = SOAPBinding.Style.DOCUMENT,
        use = SOAPBinding.Use.LITERAL,
        parameterStyle = SOAPBinding.ParameterStyle.WRAPPED
)
@XmlSeeAlso({
        AcquireLockRequest.class,
        AcquireLockResponse.class,
        ReleaseLockRequest.class,
        ReleaseLockResponse.class,
        EnqueueCommandRequest.class,
        EnqueueCommandResponse.class,
        GetDeviceStateRequest.class,
        GetDeviceStateResponse.class,
        GetCommandStatusRequest.class,
        GetCommandStatusResponse.class,
        GetCommandResultRequest.class,
        GetCommandResultResponse.class,
        ExecuteScenarioRequest.class,
        ExecuteScenarioResponse.class
})
public interface SmartDeviceControlPort {

    @WebMethod
    AcquireLockResponse acquireDeviceLock(AcquireLockRequest request);

    @WebMethod
    ReleaseLockResponse releaseDeviceLock(ReleaseLockRequest request);

    @WebMethod
    EnqueueCommandResponse enqueueDeviceCommand(EnqueueCommandRequest request);

    @WebMethod
    GetDeviceStateResponse getDeviceState(GetDeviceStateRequest request);

    @WebMethod
    GetCommandStatusResponse getCommandStatus(GetCommandStatusRequest request);

    @WebMethod
    GetCommandResultResponse getCommandResult(GetCommandResultRequest request);

    @WebMethod
    ExecuteScenarioResponse executeScenario(ExecuteScenarioRequest request);
}
