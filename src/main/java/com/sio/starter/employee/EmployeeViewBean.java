package com.sio.starter.employee;

import java.io.IOException;
import java.io.Serializable;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.omnifaces.cdi.Param;
import org.omnifaces.cdi.ViewScoped;

import com.sio.starter.web.PathId;
import com.sio.starter.web.Responses;

/** Shows the employee whose id is in the address: /employees/view/3/afsana-mimi. The name is only there to read. */
@Named("employeeView")
@ViewScoped
public class EmployeeViewBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmployeeService service;

    @Inject
    @Param(pathIndex = 0)
    private String pathId;

    private Employee employee;

    public void load() throws IOException {
        Long id = PathId.parse(pathId);
        if (id != null) {
            employee = service.findById(id).orElse(null);
        }
        if (employee == null) {
            Responses.error(404);
        }
    }

    public Employee getEmployee() { return employee; }
}
