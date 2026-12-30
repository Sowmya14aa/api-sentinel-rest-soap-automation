package com.apisentinel.automation.tests.soap;

import com.apisentinel.automation.base.BaseSoapTest;
import com.apisentinel.automation.utils.ResponseAssertions;
import com.apisentinel.automation.utils.XmlValidationUtil;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.path.xml.XmlPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("SOAP & XML Automation")
@Feature("Spring-WS Operations, WSDL & XSD Validation")
public class SoapEmployeeTests extends BaseSoapTest {

    @Test(description = "WSDL document is available at /ws/employees.wsdl and defines all 4 operations")
    @Severity(SeverityLevel.BLOCKER)
    public void wsdlIsAvailableAndExposesAllOperations() {
        Response res = soapClient.getWsdl();

        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertResponseTimeWithinThreshold(res);
        String body = res.getBody().asString();
        Assert.assertTrue(body.contains("definitions"), "WSDL missing <definitions>");
        Assert.assertTrue(body.contains("getEmployeeDetails"), "WSDL missing getEmployeeDetails");
        Assert.assertTrue(body.contains("verifyEmployee"), "WSDL missing verifyEmployee");
        Assert.assertTrue(body.contains("getDepartmentDetails"), "WSDL missing getDepartmentDetails");
        Assert.assertTrue(body.contains("getEmployeesByDepartment"), "WSDL missing getEmployeesByDepartment");
    }

    @Test(description = "getEmployeeDetails returns valid employee XML conforming to XSD")
    public void getEmployeeDetailsValidAndXsdCompliant() {
        String xml = renderTemplate("xml/get-employee-details.xml", "employeeId", "1");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 200);
        ResponseAssertions.assertResponseTimeWithinThreshold(res);
        String body = res.getBody().asString();
        XmlValidationUtil.validateSoapBodyAgainstXsd(body, XSD_PATH);

        XmlPath xp = new XmlPath(body);
        Assert.assertEquals(xp.getString("Envelope.Body.getEmployeeDetailsResponse.employee.id"), "1");
        Assert.assertFalse(xp.getString("Envelope.Body.getEmployeeDetailsResponse.employee.email").isBlank());
    }

    @Test(description = "verifyEmployee returns exists=true and active=true for active seeded employee")
    public void verifyActiveEmployeeReturnsTrue() {
        String xml = renderTemplate("xml/verify-employee.xml", "email", "aarav.sharma@apisentinel.local");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 200);
        String body = res.getBody().asString();
        XmlValidationUtil.validateSoapBodyAgainstXsd(body, XSD_PATH);

        XmlPath xp = new XmlPath(body);
        Assert.assertEquals(xp.getString("Envelope.Body.verifyEmployeeResponse.exists"), "true");
        Assert.assertEquals(xp.getString("Envelope.Body.verifyEmployeeResponse.active"), "true");
        Assert.assertEquals(xp.getString("Envelope.Body.verifyEmployeeResponse.status"), "ACTIVE");
    }

    @Test(description = "verifyEmployee returns exists=false for unknown email")
    public void verifyUnknownEmployeeReturnsFalse() {
        String xml = renderTemplate("xml/verify-employee.xml", "email", "ghost@apisentinel.local");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 200);
        String body = res.getBody().asString();
        XmlValidationUtil.validateSoapBodyAgainstXsd(body, XSD_PATH);

        XmlPath xp = new XmlPath(body);
        Assert.assertEquals(xp.getString("Envelope.Body.verifyEmployeeResponse.exists"), "false");
        Assert.assertEquals(xp.getString("Envelope.Body.verifyEmployeeResponse.active"), "false");
    }

    @Test(description = "getDepartmentDetails returns valid department XML conforming to XSD")
    public void getDepartmentDetailsValidAndXsdCompliant() {
        String xml = renderTemplate("xml/get-department-details.xml", "departmentId", "1");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 200);
        String body = res.getBody().asString();
        XmlValidationUtil.validateSoapBodyAgainstXsd(body, XSD_PATH);

        XmlPath xp = new XmlPath(body);
        Assert.assertEquals(xp.getString("Envelope.Body.getDepartmentDetailsResponse.department.id"), "1");
        Assert.assertEquals(xp.getString("Envelope.Body.getDepartmentDetailsResponse.department.code"), "ENG");
    }

    @Test(description = "getEmployeesByDepartment returns matching count and XSD-valid list")
    public void getEmployeesByDepartmentValidAndXsdCompliant() {
        String xml = renderTemplate("xml/get-employees-by-department.xml", "departmentId", "1");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 200);
        String body = res.getBody().asString();
        XmlValidationUtil.validateSoapBodyAgainstXsd(body, XSD_PATH);

        XmlPath xp = new XmlPath(body);
        int totalCount = xp.getInt("Envelope.Body.getEmployeesByDepartmentResponse.totalCount");
        Assert.assertTrue(totalCount >= 1, "Expected at least 1 employee in department 1");
    }

    @Test(description = "Non-existent employeeId returns a proper SOAP Client Fault")
    public void nonExistentEmployeeReturnsSoapFault() {
        String xml = renderTemplate("xml/get-employee-details.xml", "employeeId", "999999");
        Response res = soapClient.postXml(xml);

        Assert.assertEquals(res.getStatusCode(), 500);
        String body = res.getBody().asString();
        Assert.assertTrue(body.contains("Fault"), "Expected SOAP Fault element");
        Assert.assertTrue(body.contains("RESOURCE_NOT_FOUND"), "Expected RESOURCE_NOT_FOUND fault code");
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Missing required XML element triggers XSD validation SOAP Fault")
    public void missingElementTriggersSoapValidationFault() {
        String missingElementXml = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:emp="http://apisentinel.com/ws/employees">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <emp:getEmployeeDetailsRequest/>
                    </soapenv:Body>
                </soapenv:Envelope>
                """;
        Response res = soapClient.postXml(missingElementXml);

        Assert.assertTrue(res.getStatusCode() == 400 || res.getStatusCode() == 500);
        String body = res.getBody().asString();
        Assert.assertTrue(body.contains("Fault"), "Expected SOAP Fault for missing XML element");
        Assert.assertTrue(body.toLowerCase().contains("validation"), "Expected XSD validation error message");
    }

    @Test(description = "Negative employeeId violates xs:positiveInteger and returns SOAP Fault")
    public void negativeIdTriggersXsdSoapFault() {
        String xml = renderTemplate("xml/get-employee-details.xml", "employeeId", "-5");
        Response res = soapClient.postXml(xml);

        Assert.assertTrue(res.getStatusCode() == 400 || res.getStatusCode() == 500);
        Assert.assertTrue(res.getBody().asString().contains("Fault"), "Expected SOAP Fault for negative ID");
    }

    @Test(description = "Wrong XML namespace returns error status without stack trace leak")
    public void wrongNamespaceRejected() {
        String wrongNsXml = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:emp="http://wrong.example.com/ws">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <emp:getEmployeeDetailsRequest>
                            <emp:employeeId>1</emp:employeeId>
                        </emp:getEmployeeDetailsRequest>
                    </soapenv:Body>
                </soapenv:Envelope>
                """;
        Response res = soapClient.postXml(wrongNsXml);

        Assert.assertTrue(res.getStatusCode() >= 400, "Expected 4xx/5xx for wrong namespace");
        ResponseAssertions.assertNoStackTraceLeak(res);
    }

    @Test(description = "Malformed XML payload is rejected cleanly without stack trace leak")
    public void malformedXmlRejected() {
        String brokenXml = "<soapenv:Envelope><soapenv:Body><unclosed></soapenv:Envelope>";
        Response res = soapClient.postXml(brokenXml);

        Assert.assertTrue(res.getStatusCode() >= 400, "Expected error status for malformed XML");
        ResponseAssertions.assertNoStackTraceLeak(res);
    }
}
