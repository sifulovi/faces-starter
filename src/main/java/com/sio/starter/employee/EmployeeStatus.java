package com.sio.starter.employee;

/** Labels are in the message bundle as {@code status.<NAME>}. */
public enum EmployeeStatus {
    ACTIVE("success"), ON_LEAVE("warning"), INACTIVE("secondary");

    private final String severity;

    EmployeeStatus(String severity) {
        this.severity = severity;
    }

    /** Severity of the {@code p:tag} that shows this status. */
    public String getSeverity() {
        return severity;
    }
}
