package com.sio.starter.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class LoginService {

    private static final int MAX_FAILED_LOGINS = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    @Inject
    private UserRepository users;
    @Inject
    private Passwords passwords;
    @PersistenceContext
    private EntityManager entityManager;

    /** Empty for a wrong name, a wrong password, a locked user and an inactive user alike. */
    public Optional<User> login(String username, char[] password) {
        User user = users.findByUsername(username).orElse(null);
        if (user == null || !user.isActive() || user.isLocked()) {
            passwords.checkNothing(password);
            return Optional.empty();
        }
        if (!passwords.matches(password, user.getPasswordHash())) {
            user.recordFailedLogin(MAX_FAILED_LOGINS, Instant.now().plus(LOCK_TIME));
            users.save(user);
            return Optional.empty();
        }
        if (user.hasFailedLogins()) {
            user.clearFailedLogins();
            users.save(user);
        }
        return Optional.of(user);
    }

    /** False once the user was deactivated, or their password or permissions changed after they signed in. */
    public boolean isCurrent(UserPrincipal principal) {
        return !entityManager.createQuery(
                        "select u.id from User u where u.id = :id and u.active = true and u.securityVersion = :version", Long.class)
                .setParameter("id", principal.getId())
                .setParameter("version", principal.getSecurityVersion())
                .getResultList().isEmpty();
    }
}
