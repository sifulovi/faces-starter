package com.sio.starter.employee;

import java.io.IOException;
import java.io.Serializable;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.sio.starter.web.Responses;

/** Shows the employee in the {@code id} request parameter. */
@Named("employeeView")
@ViewScoped
public class EmployeeViewBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmployeeService service;

    /** Text, so that an address with a wrong id ends in "not found" too. */
    private String id;
    private Employee employee;

    public void load() throws IOException {
        if (id != null && id.matches("\\d{1,18}")) {
            employee = service.findById(Long.valueOf(id)).orElse(null);
        }
        if (employee == null) {
            Responses.error(404);
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Employee getEmployee() { return employee; }
}
