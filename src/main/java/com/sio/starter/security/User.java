package com.sio.starter.security;

import java.io.Serializable;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "app_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private int version;

    @NotNull
    @Size(max = 60)
    @Pattern(regexp = "[A-Za-z0-9._@-]+", message = "{user.username.pattern}")
    private String username;

    @NotNull
    @Size(max = 100)
    @Column(name = "full_name")
    private String fullName;

    @Column(name = "password_hash")
    private String passwordHash;

    private boolean active = true;

    @Column(name = "must_change_password")
    private boolean mustChangePassword = true;

    @Column(name = "security_version")
    private int securityVersion;

    @Column(name = "failed_logins")
    private int failedLogins;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_role", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public Set<Permission> permissions() {
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        roles.forEach(role -> result.addAll(role.getPermissions()));
        return result;
    }

    /** Signs out every session of this user. */
    public void endSessions() {
        securityVersion++;
    }

    public void setPassword(String hash, boolean temporary) {
        passwordHash = hash;
        mustChangePassword = temporary;
        clearFailedLogins();
        endSessions();
    }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(Instant.now());
    }

    void recordFailedLogin(int limit, Instant lockUntil) {
        if (++failedLogins >= limit) {
            failedLogins = 0;
            lockedUntil = lockUntil;
        }
    }

    void clearFailedLogins() {
        failedLogins = 0;
        lockedUntil = null;
    }

    boolean hasFailedLogins() {
        return failedLogins > 0 || lockedUntil != null;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public int getSecurityVersion() { return securityVersion; }
    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = new HashSet<>(roles); }
}
