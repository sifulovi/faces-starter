package com.sio.starter.security;

/** A rule of user and role management was broken; the key is the message for the user. */
public class AccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccessException(String messageKey) {
        super(messageKey);
    }

    public String getMessageKey() {
        return getMessage();
    }
}
