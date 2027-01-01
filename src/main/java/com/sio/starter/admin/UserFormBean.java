package com.sio.starter.admin;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.inject.Named;

import org.omnifaces.cdi.Param;
import org.omnifaces.cdi.ViewScoped;

import com.sio.starter.i18n.Messages;
import com.sio.starter.security.AccessException;
import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Role;
import com.sio.starter.security.User;
import com.sio.starter.web.PathId;
import com.sio.starter.web.Responses;

@Named("userForm")
@ViewScoped
public class UserFormBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private UserService service;
    @Inject
    private CurrentUser currentUser;
    @Inject
    private Messages messages;

    @Inject
    @Param(pathIndex = 0)
    private String pathId;

    private Long id;
    private User user = new User();
    private List<Role> roles;
    private Long[] roleIds = {};
    private String temporaryPassword;

    public void load() throws IOException {
        id = PathId.parse(pathId);
        roles = service.assignableRoles();
        if (id == null) {
            return;
        }
        User found = service.findById(id).orElse(null);
        if (found == null) {
            Responses.error(404);
        } else if (!service.canManage(found)) {
            Responses.error(403);
        } else {
            user = found;
            roleIds = found.getRoles().stream().map(Role::getId).toArray(Long[]::new);
        }
    }

    public String save() {
        if (service.isUsernameTaken(user.getUsername(), id)) {
            messages.fieldError("form:username", "user.usernameTaken");
            return null;
        }
        try {
            if (id == null) {
                temporaryPassword = service.create(user, List.of(roleIds));
                return null; // stay to show the password
            }
            service.update(id, user.getUsername(), user.getFullName(), user.isActive(), List.of(roleIds));
        } catch (AccessException e) {
            messages.error(e.getMessageKey());
            return null;
        }
        messages.keepForRedirect();
        messages.info("user.saved", user.getFullName());
        return "/admin/users?faces-redirect=true";
    }

    public boolean isNew() { return id == null; }
    /** Own roles and status are read-only. */
    public boolean isSelf() { return id != null && id.equals(currentUser.getId()); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public List<Role> getRoles() { return roles; }
    public Long[] getRoleIds() { return roleIds; }
    public void setRoleIds(Long[] roleIds) { this.roleIds = roleIds == null ? new Long[0] : roleIds; }
    public String getTemporaryPassword() { return temporaryPassword; }
}
