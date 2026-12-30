package com.apisentinel.automation.utils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

public final class XmlValidationUtil {

    private static final String SOAP_ENV_NS = "http://schemas.xmlsoap.org/soap/envelope/";

    private XmlValidationUtil() {}

    public static String loadTemplate(String resourcePath) {
        try (InputStream is = XmlValidationUtil.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("XML resource not found: " + resourcePath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to load XML template: " + resourcePath, ex);
        }
    }

    public static void validateSoapBodyAgainstXsd(String soapEnvelopeXml, String xsdResourcePath) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            Document doc = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(soapEnvelopeXml)));

            NodeList bodyList = doc.getElementsByTagNameNS(SOAP_ENV_NS, "Body");
            if (bodyList.getLength() == 0) {
                throw new AssertionError("SOAP Envelope is missing <Body>");
            }

            Element body = (Element) bodyList.item(0);
            Element payload = null;
            NodeList children = body.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                if (children.item(i) instanceof Element el) {
                    payload = el;
                    break;
                }
            }
            if (payload == null) {
                throw new AssertionError("SOAP Body has no payload element");
            }

            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            try (InputStream xsdStream = XmlValidationUtil.class.getClassLoader().getResourceAsStream(xsdResourcePath)) {
                if (xsdStream == null) {
                    throw new IllegalArgumentException("XSD resource not found: " + xsdResourcePath);
                }
                Schema schema = schemaFactory.newSchema(new javax.xml.transform.stream.StreamSource(xsdStream));
                Validator validator = schema.newValidator();
                validator.validate(new DOMSource(payload));
            }
        } catch (AssertionError ae) {
            throw ae;
        } catch (Exception ex) {
            throw new AssertionError("SOAP XML payload failed XSD validation against " + xsdResourcePath + ": " + ex.getMessage(), ex);
        }
    }
}
