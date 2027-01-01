package com.sio.starter.security;

import jakarta.security.enterprise.CallerPrincipal;

/** The signed-in user, as they were at sign-in. */
public class UserPrincipal extends CallerPrincipal {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String fullName;
    private final boolean mustChangePassword;
    private final int securityVersion;

    UserPrincipal(User user) {
        super(user.getUsername());
        id = user.getId();
        fullName = user.getFullName();
        mustChangePassword = user.isMustChangePassword();
        securityVersion = user.getSecurityVersion();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public int getSecurityVersion() { return securityVersion; }
}
