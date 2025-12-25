package com.sdc.client;

import com.sdc.common.dto.*;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class ClientGui {

    private final SmartDeviceControlPort port;

    private JTextField deviceIdField;
    private JComboBox<String> commandTypeBox;
    private JTextField payloadField;
    private JTextField clientIdField;
    private JTextField wsdlField;
    private JTextField callbackField;
    private JTextArea logArea;

    private String lockToken = null;
    private Integer lastCommandId = null;

    public ClientGui(SmartDeviceControlPort port, String wsdl, String callbackUrl) {
        this.port = port;
        buildUi(wsdl, callbackUrl);
    }

    private void buildUi(String wsdl, String callbackUrl) {
        JFrame f = new JFrame("SDC Client (GUI) — SOAP/WSDL + MQ + TX demo");
        f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        f.setSize(900, 600);

        JPanel top = new JPanel(new GridLayout(3, 4, 8, 8));
        wsdlField = new JTextField(wsdl);
        callbackField = new JTextField(callbackUrl);
        clientIdField = new JTextField("gui-client");
        deviceIdField = new JTextField("1");
        commandTypeBox = new JComboBox<>(new String[]{"ON", "OFF", "CUSTOM"});
        payloadField = new JTextField("mode=Night");

        top.add(new JLabel("WSDL URL"));
        top.add(wsdlField);
        top.add(new JLabel("Callback URL (client endpoint)"));
        top.add(callbackField);

        top.add(new JLabel("ClientId"));
        top.add(clientIdField);
        top.add(new JLabel("DeviceId"));
        top.add(deviceIdField);

        top.add(new JLabel("CommandType"));
        top.add(commandTypeBox);
        top.add(new JLabel("Payload"));
        top.add(payloadField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bLock = new JButton("Acquire Lock");
        JButton bEnq = new JButton("Enqueue Command");
        JButton bRes = new JButton("Get Result (poll)");
        JButton bRel = new JButton("Release Lock");
        JButton bState = new JButton("Get Device State");
        JButton bScenario = new JButton("Execute Scenario (devices 1,2)");

        buttons.add(bLock);
        buttons.add(bEnq);
        buttons.add(bRes);
        buttons.add(bRel);
        buttons.add(bState);
        buttons.add(bScenario);

        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea);

        f.getContentPane().setLayout(new BorderLayout(8, 8));
        f.getContentPane().add(top, BorderLayout.NORTH);
        f.getContentPane().add(buttons, BorderLayout.CENTER);
        f.getContentPane().add(scroll, BorderLayout.SOUTH);

        // actions
        bLock.addActionListener(e -> {
            try {
                int deviceId = Integer.parseInt(deviceIdField.getText().trim());
                String corr = "gui-corr-" + System.currentTimeMillis();

                AcquireLockRequest req = new AcquireLockRequest();
                req.deviceId = deviceId;
                req.clientId = clientIdField.getText().trim();
                req.requestedTtlMs = 10_000;
                req.correlationId = corr;
                req.replyToAddress = callbackField.getText().trim();

                AcquireLockResponse resp = port.acquireDeviceLock(req);
                if (resp.lockGranted) {
                    lockToken = resp.lockToken;
                    log("[LOCK] granted token=" + lockToken + " expiresAt=" + resp.expiresAtEpochMs);
                } else {
                    log("[LOCK] denied " + resp.error.errorCode + " " + resp.error.errorMessage);
                }
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        bEnq.addActionListener(e -> {
            try {
                int deviceId = Integer.parseInt(deviceIdField.getText().trim());
                String corr = "gui-corr-" + System.currentTimeMillis();

                EnqueueCommandRequest req = new EnqueueCommandRequest();
                req.deviceId = deviceId;
                req.lockToken = lockToken == null ? "" : lockToken;
                req.commandType = String.valueOf(commandTypeBox.getSelectedItem());
                req.payload = payloadField.getText();
                req.correlationId = corr;
                req.replyToAddress = callbackField.getText().trim();

                EnqueueCommandResponse resp = port.enqueueDeviceCommand(req);
                if (resp.queued) {
                    lastCommandId = resp.commandId;
                    log("[ENQ] queued commandId=" + lastCommandId);
                } else {
                    log("[ENQ] failed " + resp.error.errorCode + " " + resp.error.errorMessage);
                }
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        bRes.addActionListener(e -> {
            try {
                if (lastCommandId == null) {
                    log("[RES] No commandId yet.");
                    return;
                }
                GetCommandResultRequest req = new GetCommandResultRequest();
                req.commandId = lastCommandId;
                req.correlationId = "gui";

                GetCommandResultResponse resp = port.getCommandResult(req);
                log("[RES] status=" + resp.status + " code=" + resp.resultCode + " stateAfter=" + resp.deviceStateAfter);

                // also show callback data if received
                CallbackCommandResultRequest cb = CommandResultCallbackService.LAST.get(lastCommandId);
                if (cb != null) {
                    log("[CALLBACK-SEEN] commandId=" + cb.commandId + " stateAfter=" + cb.deviceStateAfter);
                }
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        bRel.addActionListener(e -> {
            try {
                if (lockToken == null) {
                    log("[REL] No lockToken.");
                    return;
                }
                ReleaseLockRequest req = new ReleaseLockRequest();
                req.deviceId = Integer.parseInt(deviceIdField.getText().trim());
                req.lockToken = lockToken;
                req.correlationId = "gui";

                ReleaseLockResponse resp = port.releaseDeviceLock(req);
                log("[REL] released=" + resp.released);
                if (resp.released) lockToken = null;
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        bState.addActionListener(e -> {
            try {
                int deviceId = Integer.parseInt(deviceIdField.getText().trim());
                GetDeviceStateRequest req = new GetDeviceStateRequest();
                req.deviceId = deviceId;
                req.correlationId = "gui";

                GetDeviceStateResponse resp = port.getDeviceState(req);
                log("[STATE] " + resp.currentState + " lastSeen=" + resp.lastSeenAtEpochMs);
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        bScenario.addActionListener(e -> {
            try {
                ExecuteScenarioRequest req = new ExecuteScenarioRequest();
                req.scenarioName = "NightMode";
                req.targetDeviceIds = new int[]{1, 2};
                req.correlationId = "gui-scn-" + System.currentTimeMillis();
                req.replyToAddress = callbackField.getText().trim();

                ExecuteScenarioResponse resp = port.executeScenario(req);
                log("[SCN] runId=" + resp.scenarioRunId + " accepted=" + resp.accepted +
                        " acceptedCount=" + resp.acceptedCount + " failedCount=" + resp.failedCount);
            } catch (Exception ex) {
                log("[ERR] " + ex);
            }
        });

        f.setVisible(true);
    }

    private void log(String s) {
        logArea.append(s + "\n");
    }
}