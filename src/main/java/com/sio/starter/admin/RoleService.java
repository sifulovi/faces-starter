package com.sio.starter.admin;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.sio.starter.security.AccessException;
import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Permission;
import com.sio.starter.security.RequiresPermission;
import com.sio.starter.security.Role;
import com.sio.starter.security.RoleRepository;
import com.sio.starter.security.User;
import com.sio.starter.security.UserRepository;

/** Follows the same rules as {@link UserService}; the built-in role cannot be changed at all. */
@ApplicationScoped
@Transactional
@RequiresPermission(Permission.ROLE_MANAGE)
public class RoleService {

    @Inject
    private RoleRepository roles;
    @Inject
    private UserRepository users;
    @Inject
    private CurrentUser currentUser;

    public List<Role> findAll() {
        return roles.listAll();
    }

    public Optional<Role> findById(Long id) {
        return roles.findById(id);
    }

    public int countUsers(Role role) {
        return users.findByRole(role.getId()).size();
    }

    public boolean canEdit(Role role) {
        return !role.isBuiltIn()
                && currentUser.permissions().containsAll(role.getPermissions())
                && users.findByRole(role.getId()).stream().noneMatch(u -> u.getId().equals(currentUser.getId()));
    }

    public boolean isNameTaken(String name, Long exceptId) {
        return roles.findByName(name).filter(r -> !r.getId().equals(exceptId)).isPresent();
    }

    public void save(Long id, String name, String description, Set<Permission> chosen) {
        Set<Permission> permissions = Permission.complete(chosen);
        if (!currentUser.permissions().containsAll(permissions)) {
            throw new AccessException("role.moreAccess");
        }
        Role role = id == null ? new Role() : editable(id);
        boolean accessChanged = id != null && !permissions.equals(role.getPermissions());
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissions);
        roles.save(role);
        if (accessChanged) {
            for (User user : users.findByRole(id)) {
                user.endSessions();
                users.save(user);
            }
        }
    }

    public void delete(Long id) {
        Role role = editable(id);
        if (!users.findByRole(id).isEmpty()) {
            throw new AccessException("role.inUse");
        }
        roles.delete(role);
    }

    private Role editable(Long id) {
        Role role = roles.findById(id).orElseThrow(() -> new AccessException("role.gone"));
        if (!canEdit(role)) {
            throw new AccessException("role.notEditable");
        }
        return role;
    }
}
