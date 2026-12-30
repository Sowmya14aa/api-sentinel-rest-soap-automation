package com.apisentinel.automation.base;

import com.apisentinel.automation.clients.SoapClient;
import com.apisentinel.automation.utils.XmlValidationUtil;

public abstract class BaseSoapTest {

    protected static final String XSD_PATH = "xml/employees.xsd";
    protected final SoapClient soapClient = new SoapClient();

    protected String renderTemplate(String resourcePath, String placeholder, String value) {
        return XmlValidationUtil.loadTemplate(resourcePath).replace("${" + placeholder + "}", value);
    }
}
