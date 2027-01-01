package com.sio.starter.security;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;

/** The signed-in user, for pages ({@code #{user.can('employee.edit')}}) and beans. */
@Named("user")
@RequestScoped
public class CurrentUser {

    @Inject
    private SecurityContext securityContext;

    public Optional<UserPrincipal> principal() {
        return securityContext.getPrincipalsByType(UserPrincipal.class).stream().findFirst();
    }

    public boolean can(String code) {
        return securityContext.isCallerInRole(code);
    }

    public boolean can(Permission permission) {
        return can(permission.getCode());
    }

    public Set<Permission> permissions() {
        return Arrays.stream(Permission.values()).filter(this::can)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Permission.class)));
    }

    public Long getId() { return principal().map(UserPrincipal::getId).orElse(null); }
    public String getFullName() { return principal().map(UserPrincipal::getFullName).orElse(""); }
}
