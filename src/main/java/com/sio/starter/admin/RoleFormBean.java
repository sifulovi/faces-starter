package com.sio.starter.admin;

import java.io.IOException;
import java.io.Serializable;
import java.util.Set;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.omnifaces.cdi.Param;
import org.omnifaces.cdi.ViewScoped;

import com.sio.starter.i18n.Messages;
import com.sio.starter.security.AccessException;
import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Permission;
import com.sio.starter.security.Role;
import com.sio.starter.web.PathId;
import com.sio.starter.web.Responses;

@Named("roleForm")
@ViewScoped
public class RoleFormBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private RoleService service;
    @Inject
    private CurrentUser currentUser;
    @Inject
    private Messages messages;

    @Inject
    @Param(pathIndex = 0)
    private String pathId;

    private Long id;
    private Role role = new Role();
    private Permission[] permissions = {};

    public void load() throws IOException {
        id = PathId.parse(pathId);
        if (id == null) {
            return;
        }
        Role found = service.findById(id).orElse(null);
        if (found == null) {
            Responses.error(404);
        } else if (!service.canEdit(found)) {
            Responses.error(403);
        } else {
            role = found;
            permissions = found.getPermissions().toArray(Permission[]::new);
        }
    }

    public String save() {
        if (service.isNameTaken(role.getName(), id)) {
            messages.fieldError("form:name", "role.nameTaken");
            return null;
        }
        try {
            service.save(id, role.getName(), role.getDescription(), Set.of(permissions));
        } catch (AccessException e) {
            messages.error(e.getMessageKey());
            return null;
        }
        messages.keepForRedirect();
        messages.info("role.saved", role.getName());
        return "/admin/roles?faces-redirect=true";
    }

    public boolean isNew() { return id == null; }
    /** Only permissions the signed-in user has can be given. */
    public Set<Permission> getAvailable() { return currentUser.permissions(); }

    public Long getId() { return id; }
    public Role getRole() { return role; }
    public Permission[] getPermissions() { return permissions; }
    public void setPermissions(Permission[] permissions) { this.permissions = permissions == null ? new Permission[0] : permissions; }
}
