package com.sio.starter.employee;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;

/** Search criteria of the employee list. An empty field matches everything. */
public class EmployeeFilter implements Serializable {

    private static final long serialVersionUID = 1L;

    private String text;
    private Department department;
    private EmployeeStatus status;

    /** Pattern for {@code like}; the user's own % and _ work as wildcards. */
    String textPattern() {
        return text == null ? "%" : "%" + text.strip().toLowerCase(Locale.ROOT) + "%";
    }

    List<Department> departments() {
        return department == null ? List.of(Department.values()) : List.of(department);
    }

    List<EmployeeStatus> statuses() {
        return status == null ? List.of(EmployeeStatus.values()) : List.of(status);
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public EmployeeStatus getStatus() { return status; }
    public void setStatus(EmployeeStatus status) { this.status = status; }
}
