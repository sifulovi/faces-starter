package com.sio.starter.admin;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.sio.starter.security.AccessException;
import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Passwords;
import com.sio.starter.security.Permission;
import com.sio.starter.security.RequiresPermission;
import com.sio.starter.security.Role;
import com.sio.starter.security.RoleRepository;
import com.sio.starter.security.User;
import com.sio.starter.security.UserRepository;

/**
 * Two rules keep this safe: nobody can give or take away access they do not have themselves, and nobody can change
 * their own roles or deactivate themselves. So there is always an administrator left.
 */
@ApplicationScoped
@Transactional
@RequiresPermission(Permission.USER_MANAGE)
public class UserService {

    @Inject
    private UserRepository users;
    @Inject
    private RoleRepository roles;
    @Inject
    private Passwords passwords;
    @Inject
    private CurrentUser currentUser;

    public List<User> findAll() {
        return users.listAll();
    }

    public Optional<User> findById(Long id) {
        return users.findById(id);
    }

    /** Roles the signed-in user can give to others. */
    public List<Role> assignableRoles() {
        return roles.listAll().stream().filter(this::canAssign).toList();
    }

    public boolean canManage(User user) {
        return currentUser.permissions().containsAll(user.permissions());
    }

    public boolean isUsernameTaken(String username, Long exceptId) {
        return users.findByUsername(username).filter(u -> !u.getId().equals(exceptId)).isPresent();
    }

    /** Returns the temporary password; it is not stored and cannot be shown again. */
    public String create(User user, Collection<Long> roleIds) {
        String password = passwords.temporary();
        user.setRoles(load(roleIds));
        user.setPassword(passwords.hash(password), true);
        users.save(user);
        return password;
    }

    public void update(Long id, String username, String fullName, boolean active, Collection<Long> roleIds) {
        User user = manageable(id);
        user.setUsername(username);
        user.setFullName(fullName);
        if (!id.equals(currentUser.getId())) {
            Set<Role> newRoles = load(roleIds);
            if (active != user.isActive() || !newRoles.equals(user.getRoles())) {
                user.setActive(active);
                user.setRoles(newRoles);
                user.endSessions();
            }
        }
        users.save(user);
    }

    /** Returns the new temporary password. */
    public String resetPassword(Long id) {
        User user = manageable(id);
        String password = passwords.temporary();
        user.setPassword(passwords.hash(password), true);
        users.save(user);
        return password;
    }

    private User manageable(Long id) {
        User user = users.findById(id).orElseThrow(() -> new AccessException("user.gone"));
        if (!canManage(user)) {
            throw new AccessException("user.moreAccess");
        }
        return user;
    }

    private Set<Role> load(Collection<Long> roleIds) {
        Set<Role> result = roleIds.stream()
                .map(id -> roles.findById(id).orElseThrow(() -> new AccessException("role.gone")))
                .collect(Collectors.toSet());
        if (!result.stream().allMatch(this::canAssign)) {
            throw new AccessException("role.moreAccess");
        }
        return result;
    }

    private boolean canAssign(Role role) {
        return currentUser.permissions().containsAll(role.getPermissions());
    }
}
