package com.sio.starter.web;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import com.sio.starter.employee.Department;
import com.sio.starter.employee.EmployeeStatus;

/** Choices for dropdowns. */
@Named("options")
@ApplicationScoped
public class OptionsBean {

    public Department[] getDepartments() { return Department.values(); }
    public EmployeeStatus[] getStatuses() { return EmployeeStatus.values(); }
}
