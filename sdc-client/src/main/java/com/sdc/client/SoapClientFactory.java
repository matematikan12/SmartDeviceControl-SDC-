package com.sdc.client;

import com.sdc.common.dto.SmartDeviceControlPort;
import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.net.URL;

public class SoapClientFactory {

    public static SmartDeviceControlPort create(String wsdlUrl) throws Exception {
        URL url = new URL(wsdlUrl);
        QName serviceName = new QName("http://sdc.com/ws", "SmartDeviceControlService");
        Service svc = Service.create(url, serviceName);
        return svc.getPort(SmartDeviceControlPort.class);
    }
}