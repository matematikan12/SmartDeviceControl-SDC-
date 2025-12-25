package com.sdc.client;

import com.sdc.common.dto.*;
import jakarta.jws.WebService;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@WebService(
        endpointInterface = "com.sdc.common.dto.CommandResultCallbackPort",
        targetNamespace = "http://sdc.com/callback",
        serviceName = "CommandResultCallbackService"
)
public class CommandResultCallbackService implements CommandResultCallbackPort {

    // store last callback per commandId (for GUI)
    public static final ConcurrentMap<Integer, CallbackCommandResultRequest> LAST = new ConcurrentHashMap<>();

    @Override
    public CallbackCommandResultResponse callbackCommandResult(CallbackCommandResultRequest request) {
        LAST.put(request.commandId, request);
        System.out.println("[CALLBACK] commandId=" + request.commandId + " status=" + request.status +
                " resultCode=" + request.resultCode + " stateAfter=" + request.deviceStateAfter);
        CallbackCommandResultResponse resp = new CallbackCommandResultResponse();
        resp.ack = true;
        return resp;
    }
}