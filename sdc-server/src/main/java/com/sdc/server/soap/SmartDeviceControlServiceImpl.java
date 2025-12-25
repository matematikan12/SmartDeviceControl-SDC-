package com.sdc.server.soap;

import com.sdc.common.dto.*;
import com.sdc.server.corba.*;
import jakarta.jws.WebService;

@WebService(
        endpointInterface = "com.sdc.common.dto.SmartDeviceControlPort",
        targetNamespace = "http://sdc.com/ws",
        serviceName = "SmartDeviceControlService"
)
public class SmartDeviceControlServiceImpl implements SmartDeviceControlPort {

    private final AcquireDeviceLockComponent acquireLock;
    private final ReleaseDeviceLockComponent releaseLock;
    private final EnqueueDeviceCommandComponent enqueueCommand;
    private final GetDeviceStateComponent getDeviceState;
    private final GetCommandStatusComponent getCommandStatus;
    private final GetCommandResultComponent getCommandResult;
    private final com.sdc.server.corba.ExecuteScenarioComponent executeScenario;

    public SmartDeviceControlServiceImpl(AcquireDeviceLockComponent acquireLock,
                                        ReleaseDeviceLockComponent releaseLock,
                                        EnqueueDeviceCommandComponent enqueueCommand,
                                        GetDeviceStateComponent getDeviceState,
                                        GetCommandStatusComponent getCommandStatus,
                                        GetCommandResultComponent getCommandResult,
                                        com.sdc.server.corba.ExecuteScenarioComponent executeScenario) {
        this.acquireLock = acquireLock;
        this.releaseLock = releaseLock;
        this.enqueueCommand = enqueueCommand;
        this.getDeviceState = getDeviceState;
        this.getCommandStatus = getCommandStatus;
        this.getCommandResult = getCommandResult;
        this.executeScenario = executeScenario;
    }

    @Override public AcquireLockResponse acquireDeviceLock(AcquireLockRequest request) { return acquireLock.execute(request); }
    @Override public ReleaseLockResponse releaseDeviceLock(ReleaseLockRequest request) { return releaseLock.execute(request); }
    @Override public EnqueueCommandResponse enqueueDeviceCommand(EnqueueCommandRequest request) { return enqueueCommand.execute(request); }
    @Override public GetDeviceStateResponse getDeviceState(GetDeviceStateRequest request) { return getDeviceState.execute(request); }
    @Override public GetCommandStatusResponse getCommandStatus(GetCommandStatusRequest request) { return getCommandStatus.execute(request); }
    @Override public GetCommandResultResponse getCommandResult(GetCommandResultRequest request) { return getCommandResult.execute(request); }
    @Override public ExecuteScenarioResponse executeScenario(ExecuteScenarioRequest request) { return executeScenario.execute(request); }
}