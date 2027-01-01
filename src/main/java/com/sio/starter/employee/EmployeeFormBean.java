package com.sio.starter.employee;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.sio.starter.data.Conflicts;
import com.sio.starter.i18n.Messages;
import com.sio.starter.web.Responses;

/** Creates an employee, or edits the one in the {@code id} request parameter. */
@Named("employeeForm")
@ViewScoped
public class EmployeeFormBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmployeeService service;
    @Inject
    private Messages messages;

    private Long id;
    private Employee employee = new Employee();

    public void load() throws IOException {
        if (id == null) {
            return;
        }
        var found = service.findById(id);
        if (found.isPresent()) {
            employee = found.get();
        } else {
            Responses.error(404);
        }
    }

    public String save() {
        if (service.isEmailTaken(employee.getEmail(), employee.getId())) {
            messages.fieldError("form:email", "employee.emailTaken");
            return null;
        }
        try {
            service.save(employee);
        } catch (RuntimeException e) {
            if (!Conflicts.isConflict(e)) {
                throw e;
            }
            messages.error("conflict");
            return null;
        }
        messages.keepForRedirect();
        messages.info("employee.saved", employee.getName());
        return "/employees/list?faces-redirect=true";
    }

    public boolean isNew() { return employee.getId() == null; }
    public LocalDate getToday() { return LocalDate.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Employee getEmployee() { return employee; }
}
