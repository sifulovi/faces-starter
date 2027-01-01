package com.sio.starter.security;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.CustomFormAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;

/** Login through our own page; {@link UserIdentityStore} checks the password. */
@CustomFormAuthenticationMechanismDefinition(
        loginToContinue = @LoginToContinue(loginPage = "/login?continue=true", useForwardToLogin = false, errorPage = ""))
@DeclareRoles({"employee.view", "employee.edit", "employee.delete", "user.manage", "role.manage"})
@ApplicationScoped
public class SecurityConfig {
}
