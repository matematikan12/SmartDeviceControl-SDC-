package com.sdc.client;

import com.sdc.common.dto.SmartDeviceControlPort;
import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

public class ClientMain {

    private static final Logger log = LoggerFactory.getLogger(ClientMain.class);

    public static void main(String[] args) throws Exception {

        String wsdl = "http://localhost:8080/sdc?wsdl";

        // 🔑 Read callback port from JVM properties
        int callbackPort = Integer.parseInt(
                System.getProperty("client.callback.port", "8090")
        );

        String callbackUrl = "http://localhost:" + callbackPort + "/callback";

        // Publish callback endpoint (client-side service)
        Endpoint.publish(callbackUrl, new CommandResultCallbackService());
        log.info("Callback endpoint started: {} (WSDL: {}?wsdl)", callbackUrl, callbackUrl);

        SmartDeviceControlPort port = SoapClientFactory.create(wsdl);

        // Start GUI (Windows requirement)
        SwingUtilities.invokeLater(() ->
                new ClientGui(port, wsdl, callbackUrl)
        );
    }
}
