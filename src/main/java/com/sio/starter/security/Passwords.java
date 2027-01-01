package com.sio.starter.security;

import java.security.SecureRandom;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

/** Hashes passwords and creates temporary ones. */
@ApplicationScoped
public class Passwords {

    public static final int MIN_LENGTH = 10;

    /** Without characters that are easy to confuse, such as 0/O and 1/l. */
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TEMPORARY_LENGTH = 14;

    @Inject
    private Pbkdf2PasswordHash hash;

    private final SecureRandom random = new SecureRandom();
    private String unknownUserHash;

    @PostConstruct
    void init() {
        // The defaults of Jakarta Security are too weak. Hashes store their parameters, so these can be raised later.
        hash.initialize(Map.of(
                "Pbkdf2PasswordHash.Algorithm", "PBKDF2WithHmacSHA512",
                "Pbkdf2PasswordHash.Iterations", "210000",
                "Pbkdf2PasswordHash.SaltSizeBytes", "16",
                "Pbkdf2PasswordHash.KeySizeBytes", "32"));
        unknownUserHash = hash(temporary());
    }

    public String hash(String password) {
        return hash.generate(password.toCharArray());
    }

    public boolean matches(char[] password, String storedHash) {
        return hash.verify(password, storedHash);
    }

    /** Takes as long as a real check, so response times do not reveal which usernames exist. */
    void checkNothing(char[] password) {
        hash.verify(password, unknownUserHash);
    }

    public String temporary() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < TEMPORARY_LENGTH; i++) {
            password.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return password.toString();
    }
}
