package com.apisentinel.app.soap;

import com.apisentinel.app.config.SoapConfig;
import com.apisentinel.app.dto.DepartmentResponse;
import com.apisentinel.app.dto.EmployeeResponse;
import com.apisentinel.app.service.DepartmentService;
import com.apisentinel.app.service.EmployeeService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.util.List;

@Endpoint
public class EmployeeSoapEndpoint {

    private static final String NS = SoapConfig.NAMESPACE_URI;

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final DocumentBuilderFactory docFactory;

    public EmployeeSoapEndpoint(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.docFactory = DocumentBuilderFactory.newInstance();
        this.docFactory.setNamespaceAware(true);
    }

    @PayloadRoot(namespace = NS, localPart = "getEmployeeDetailsRequest")
    @ResponsePayload
    public Element getEmployeeDetails(@RequestPayload Element request) {
        long employeeId = readPositiveLong(request, "employeeId");
        EmployeeResponse emp = employeeService.getById(employeeId);

        Document doc = newDocument();
        Element response = createElement(doc, "getEmployeeDetailsResponse");
        response.appendChild(buildEmployeeElement(doc, "employee", emp));
        doc.appendChild(response);
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "verifyEmployeeRequest")
    @ResponsePayload
    public Element verifyEmployee(@RequestPayload Element request) {
        String email = readRequiredText(request, "email");
        EmployeeResponse emp = employeeService.findByEmailOrNull(email);

        Document doc = newDocument();
        Element response = createElement(doc, "verifyEmployeeResponse");
        boolean exists = emp != null;
        boolean active = exists && "ACTIVE".equalsIgnoreCase(emp.status());

        appendText(doc, response, "exists", String.valueOf(exists));
        appendText(doc, response, "active", String.valueOf(active));
        if (exists) {
            appendText(doc, response, "employeeId", String.valueOf(emp.id()));
            appendText(doc, response, "fullName", emp.firstName() + " " + emp.lastName());
            appendText(doc, response, "status", emp.status());
            appendText(doc, response, "departmentName", emp.departmentName());
        }
        doc.appendChild(response);
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "getDepartmentDetailsRequest")
    @ResponsePayload
    public Element getDepartmentDetails(@RequestPayload Element request) {
        long departmentId = readPositiveLong(request, "departmentId");
        DepartmentResponse dept = departmentService.getById(departmentId);

        Document doc = newDocument();
        Element response = createElement(doc, "getDepartmentDetailsResponse");
        Element deptEl = createElement(doc, "department");
        appendText(doc, deptEl, "id", String.valueOf(dept.id()));
        appendText(doc, deptEl, "code", dept.code());
        appendText(doc, deptEl, "name", dept.name());
        if (dept.location() != null && !dept.location().isBlank()) {
            appendText(doc, deptEl, "location", dept.location());
        }
        appendText(doc, deptEl, "employeeCount", String.valueOf(dept.employeeCount()));
        response.appendChild(deptEl);
        doc.appendChild(response);
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "getEmployeesByDepartmentRequest")
    @ResponsePayload
    public Element getEmployeesByDepartment(@RequestPayload Element request) {
        long departmentId = readPositiveLong(request, "departmentId");
        DepartmentResponse dept = departmentService.getById(departmentId);
        List<EmployeeResponse> employees = employeeService.listByDepartment(departmentId);

        Document doc = newDocument();
        Element response = createElement(doc, "getEmployeesByDepartmentResponse");
        appendText(doc, response, "departmentId", String.valueOf(dept.id()));
        appendText(doc, response, "departmentName", dept.name());
        appendText(doc, response, "totalCount", String.valueOf(employees.size()));
        for (EmployeeResponse emp : employees) {
            response.appendChild(buildEmployeeElement(doc, "employees", emp));
        }
        doc.appendChild(response);
        return response;
    }

    private Element buildEmployeeElement(Document doc, String wrapperName, EmployeeResponse emp) {
        Element el = createElement(doc, wrapperName);
        appendText(doc, el, "id", String.valueOf(emp.id()));
        appendText(doc, el, "firstName", emp.firstName());
        appendText(doc, el, "lastName", emp.lastName());
        appendText(doc, el, "email", emp.email());
        appendText(doc, el, "phone", emp.phone());
        appendText(doc, el, "jobTitle", emp.jobTitle());
        appendText(doc, el, "salary", emp.salary().toPlainString());
        appendText(doc, el, "hireDate", emp.hireDate().toString());
        appendText(doc, el, "status", emp.status());
        appendText(doc, el, "departmentId", String.valueOf(emp.departmentId()));
        appendText(doc, el, "departmentName", emp.departmentName());
        return el;
    }

    private long readPositiveLong(Element parent, String tagName) {
        String text = readRequiredText(parent, tagName);
        try {
            long value = Long.parseLong(text);
            if (value <= 0) {
                throw new SoapFaultException("INVALID_ID", tagName + " must be a positive integer");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new SoapFaultException("INVALID_ID", tagName + " must be a valid positive integer");
        }
    }

    private String readRequiredText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagNameNS(NS, tagName);
        if (nodes.getLength() == 0) {
            throw new SoapFaultException("MISSING_ELEMENT", "Required XML element missing: " + tagName);
        }
        String value = nodes.item(0).getTextContent();
        if (value == null || value.trim().isEmpty()) {
            throw new SoapFaultException("EMPTY_ELEMENT", "XML element cannot be blank: " + tagName);
        }
        return value.trim();
    }

    private Document newDocument() {
        try {
            return docFactory.newDocumentBuilder().newDocument();
        } catch (ParserConfigurationException ex) {
            throw new IllegalStateException("Failed to create XML document", ex);
        }
    }

    private Element createElement(Document doc, String localName) {
        return doc.createElementNS(NS, localName);
    }

    private void appendText(Document doc, Element parent, String localName, String text) {
        Element child = createElement(doc, localName);
        child.setTextContent(text);
        parent.appendChild(child);
    }
}
