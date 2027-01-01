package com.sio.starter.admin;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.sio.starter.i18n.Messages;
import com.sio.starter.security.AccessException;
import com.sio.starter.security.Role;
import com.sio.starter.security.User;

@Named("users")
@ViewScoped
public class UsersBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private UserService service;
    @Inject
    private Messages messages;

    private List<User> all;
    private User passwordUser;
    private String temporaryPassword;

    @PostConstruct
    void load() {
        all = service.findAll();
    }

    public void resetPassword(User user) {
        try {
            temporaryPassword = service.resetPassword(user.getId());
            passwordUser = user;
        } catch (AccessException e) {
            messages.error(e.getMessageKey());
        }
        load();
    }

    public void clearPassword() {
        temporaryPassword = null;
        passwordUser = null;
    }

    public String roleNames(User user) {
        return user.getRoles().stream().map(Role::getName).sorted().collect(Collectors.joining(", "));
    }

    public boolean canManage(User user) {
        return service.canManage(user);
    }

    public List<User> getAll() { return all; }
    public User getPasswordUser() { return passwordUser; }
    public String getTemporaryPassword() { return temporaryPassword; }
}
