package com.sio.starter.i18n;

import java.io.IOException;
import java.io.Serializable;
import java.util.Locale;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.Cookie;

import org.omnifaces.util.Faces;

/** Language of the current user: the cookie of an earlier choice, otherwise the browser's language. */
@Named
@SessionScoped
public class LocaleBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String COOKIE = "starter.lang";

    private Locale locale;

    @PostConstruct
    void init() {
        FacesContext context = FacesContext.getCurrentInstance();
        Object cookie = context.getExternalContext().getRequestCookieMap().get(COOKIE);
        locale = cookie instanceof Cookie c
                ? supported(c.getValue())
                : supported(context.getExternalContext().getRequestLocale().getLanguage());
    }

    /** Remembers the language and opens the current address again. */
    public void change(String language) throws IOException {
        locale = supported(language);
        FacesContext context = FacesContext.getCurrentInstance();
        String path = context.getExternalContext().getRequestContextPath();
        context.getExternalContext().addResponseCookie(COOKIE, locale.getLanguage(),
                Map.of("path", path.isEmpty() ? "/" : path, "maxAge", 365 * 24 * 60 * 60, "httpOnly", true));
        // One slash at the start: "//name" would lead to another site.
        context.getExternalContext().redirect(Faces.getRequestURIWithQueryString().replaceFirst("^/+", "/"));
    }

    private static Locale supported(String language) {
        return "bn".equals(language) ? Locale.of("bn", "BD") : Locale.ENGLISH;
    }

    public String getLanguage() { return locale.getLanguage(); }
    public Locale getLocale() { return locale; }
}
