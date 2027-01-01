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

@Named("roles")
@ViewScoped
public class RolesBean implements Serializable {

    private static final long serialVersionUID = 1L;

    /** One row of the list. */
    public record Row(Role role, String permissions, int users, boolean editable) implements Serializable {
    }

    @Inject
    private RoleService service;
    @Inject
    private Messages messages;

    private List<Row> all;

    @PostConstruct
    void load() {
        all = service.findAll().stream()
                .map(r -> new Row(r, permissionNames(r), service.countUsers(r), service.canEdit(r)))
                .toList();
    }

    public void delete(Role role) {
        try {
            service.delete(role.getId());
            messages.info("role.deleted", role.getName());
        } catch (AccessException e) {
            messages.error(e.getMessageKey());
        }
        load();
    }

    private String permissionNames(Role role) {
        return role.isBuiltIn() ? messages.get("role.everything") : role.getPermissions().stream().sorted()
                .map(p -> messages.get("permission." + p)).collect(Collectors.joining(", "));
    }

    public List<Row> getAll() { return all; }
}
