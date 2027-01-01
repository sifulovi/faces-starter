package com.sio.starter.i18n;

import java.io.Serializable;
import java.text.MessageFormat;
import java.util.ResourceBundle;

import jakarta.enterprise.context.Dependent;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;

/** Translated text and notifications for beans. */
@Dependent
public class Messages implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    @Inject
    private LocaleBean localeBean;

    public String get(String key, Object... args) {
        // Not through FacesContext: it does not know the chosen language yet while a view action runs.
        ResourceBundle bundle = ResourceBundle.getBundle("com.sio.starter.i18n.messages", localeBean.getLocale(), NO_FALLBACK);
        return new MessageFormat(bundle.getString(key), localeBean.getLocale()).format(args);
    }

    public void info(String key, Object... args) {
        add(null, FacesMessage.SEVERITY_INFO, key, args);
    }

    public void error(String key, Object... args) {
        add(null, FacesMessage.SEVERITY_ERROR, key, args);
    }

    public void fieldError(String clientId, String key, Object... args) {
        add(clientId, FacesMessage.SEVERITY_ERROR, key, args);
        FacesContext.getCurrentInstance().validationFailed();
    }

    /** Shows the messages of this request on the page it redirects to. */
    public void keepForRedirect() {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
    }

    private void add(String clientId, FacesMessage.Severity severity, String key, Object... args) {
        FacesContext.getCurrentInstance().addMessage(clientId, new FacesMessage(severity, get(key, args), null));
    }
}
