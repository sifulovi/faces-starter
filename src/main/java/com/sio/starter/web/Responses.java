package com.sio.starter.web;

import java.io.IOException;

import jakarta.faces.context.FacesContext;

public final class Responses {

    private Responses() {
    }

    /** Ends the request with the error page for this status. */
    public static void error(int status) throws IOException {
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().responseSendError(status, null);
        context.responseComplete();
    }
}
