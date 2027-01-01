package com.sio.starter.web;

import java.io.IOException;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.sio.starter.i18n.Messages;

@Named("login")
@RequestScoped
public class LoginBean {

    @Inject
    private SecurityContext securityContext;
    @Inject
    private Messages messages;

    private String username;
    private String password;
    private boolean continued;

    public void signIn() throws IOException {
        FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext external = context.getExternalContext();
        HttpServletRequest request = (HttpServletRequest) external.getRequest();

        // A session id from before the sign-in must not stay valid after it.
        external.getSession(true);
        request.changeSessionId();

        AuthenticationStatus status = securityContext.authenticate(request, (HttpServletResponse) external.getResponse(),
                AuthenticationParameters.withParams()
                        .credential(new UsernamePasswordCredential(username, password))
                        .newAuthentication(!continued));
        switch (status) {
            case SEND_CONTINUE -> context.responseComplete(); // on the way to the page that was asked for
            case SUCCESS -> external.redirect(external.getRequestContextPath() + "/dashboard");
            default -> messages.error("login.failed");
        }
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    /** True when the server sent the user here from a protected page. */
    public boolean isContinued() { return continued; }
    public void setContinued(boolean continued) { this.continued = continued; }
}
