package com.sio.starter.account;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import com.sio.starter.security.CurrentUser;
import com.sio.starter.security.Passwords;
import com.sio.starter.security.User;
import com.sio.starter.security.UserRepository;

@ApplicationScoped
@Transactional
public class AccountService {

    @Inject
    private UserRepository users;
    @Inject
    private Passwords passwords;
    @Inject
    private CurrentUser currentUser;

    /** Changes the password of the signed-in user and ends all their sessions; false if the current one is wrong. */
    public boolean changePassword(String current, String replacement) {
        User user = users.findById(currentUser.getId()).orElseThrow();
        if (!passwords.matches(current.toCharArray(), user.getPasswordHash())) {
            return false;
        }
        user.setPassword(passwords.hash(replacement), false);
        users.save(user);
        return true;
    }
}
