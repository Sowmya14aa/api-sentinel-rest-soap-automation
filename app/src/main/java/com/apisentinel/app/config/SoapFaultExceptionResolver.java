package com.apisentinel.app.config;

import com.apisentinel.app.exception.ResourceNotFoundException;
import com.apisentinel.app.soap.SoapFaultException;
import org.springframework.ws.soap.SoapFault;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

import javax.xml.namespace.QName;

public class SoapFaultExceptionResolver extends SoapFaultMappingExceptionResolver {

    private static final QName CODE = new QName("errorCode");
    private static final QName MESSAGE = new QName("errorMessage");

    @Override
    protected void customizeFault(Object endpoint, Exception ex, SoapFault fault) {
        SoapFaultDetail detail = fault.addFaultDetail();
        if (ex instanceof SoapFaultException sfe) {
            detail.addFaultDetailElement(CODE).addText(sfe.getErrorCode());
            detail.addFaultDetailElement(MESSAGE).addText(sfe.getMessage());
        } else if (ex instanceof ResourceNotFoundException) {
            detail.addFaultDetailElement(CODE).addText("RESOURCE_NOT_FOUND");
            detail.addFaultDetailElement(MESSAGE).addText(ex.getMessage());
        } else if (ex instanceof IllegalArgumentException) {
            detail.addFaultDetailElement(CODE).addText("INVALID_ARGUMENT");
            detail.addFaultDetailElement(MESSAGE).addText(ex.getMessage());
        } else {
            detail.addFaultDetailElement(CODE).addText("INTERNAL_ERROR");
            detail.addFaultDetailElement(MESSAGE).addText("An unexpected SOAP service error occurred");
        }
    }
}
