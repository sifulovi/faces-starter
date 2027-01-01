package com.sio.starter.security;

import java.util.Set;
import java.util.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.sio.starter.data.DatabaseMigration.DatabaseReady;

/** Creates the user "admin" in an empty database. Its password must be changed at the first sign-in. */
@ApplicationScoped
public class AdminBootstrap {

    private static final Logger LOG = Logger.getLogger(AdminBootstrap.class.getName());

    @Inject
    private UserRepository users;
    @Inject
    private RoleRepository roles;
    @Inject
    private Passwords passwords;

    @Transactional
    void createAdmin(@Observes DatabaseReady event) {
        if (!users.listAll().isEmpty()) {
            return;
        }
        String chosen = System.getenv("STARTER_ADMIN_PASSWORD");
        boolean random = chosen == null || chosen.isBlank();
        String password = random ? passwords.temporary() : chosen;

        User admin = new User();
        admin.setUsername("admin");
        admin.setFullName("Administrator");
        admin.setRoles(Set.of(roles.findByName("Administrator").orElseThrow()));
        admin.setPassword(passwords.hash(password), true);
        users.save(admin);

        LOG.info(random
                ? "Created the first user. Username: admin, temporary password: " + password
                : "Created the first user. Username: admin, password from STARTER_ADMIN_PASSWORD");
    }
}
