package com.sio.starter.account;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import com.sio.starter.i18n.Messages;
import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Passwords;
import com.sio.starter.security.UserPrincipal;

/** Password change and sign-out. */
@Named("account")
@RequestScoped
public class AccountBean {

    @Inject
    private AccountService service;
    @Inject
    private CurrentUser currentUser;
    @Inject
    private Messages messages;

    private String current;
    private String replacement;
    private String repeated;

    public String changePassword() throws ServletException {
        if (!replacement.equals(repeated)) {
            messages.fieldError("form:repeated", "account.notSame");
            return null;
        }
        if (replacement.equals(current)) {
            messages.fieldError("form:replacement", "account.unchanged");
            return null;
        }
        if (!service.changePassword(current, replacement)) {
            messages.fieldError("form:current", "account.wrongPassword");
            return null;
        }
        signOut();
        return "/login?faces-redirect=true&changed=true";
    }

    public String signOut() throws ServletException {
        FacesContext context = FacesContext.getCurrentInstance();
        ((HttpServletRequest) context.getExternalContext().getRequest()).logout();
        context.getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public boolean isForced() { return currentUser.principal().map(UserPrincipal::isMustChangePassword).orElse(false); }
    public int getMinLength() { return Passwords.MIN_LENGTH; }

    public String getCurrent() { return current; }
    public void setCurrent(String current) { this.current = current; }
    public String getReplacement() { return replacement; }
    public void setReplacement(String replacement) { this.replacement = replacement; }
    public String getRepeated() { return repeated; }
    public void setRepeated(String repeated) { this.repeated = repeated; }
}
