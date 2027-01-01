package com.sio.starter.security;

import java.util.EnumSet;
import java.util.Set;

/**
 * What a role can allow. The {@link #code} is the Jakarta Security role name, as in {@code #{user.can('employee.edit')}}.
 * A new permission also needs its code in {@link SecurityConfig} and a label ({@code permission.<NAME>}) in the messages.
 */
public enum Permission {
    EMPLOYEE_VIEW("employee.view"),
    EMPLOYEE_EDIT("employee.edit"),
    EMPLOYEE_DELETE("employee.delete"),
    USER_MANAGE("user.manage"),
    ROLE_MANAGE("role.manage");

    private final String code;

    Permission(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /** Adds what the given permissions cannot work without. */
    public static Set<Permission> complete(Set<Permission> permissions) {
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        result.addAll(permissions);
        if (result.contains(EMPLOYEE_EDIT) || result.contains(EMPLOYEE_DELETE)) {
            result.add(EMPLOYEE_VIEW);
        }
        return result;
    }
}
