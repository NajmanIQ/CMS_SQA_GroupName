package com.cms.user_management_service.user;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final SessionStore sessionStore;
    private final String dummyHash;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder, SessionStore sessionStore) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.sessionStore = sessionStore;
        // Used so that login for an unknown email takes about as long as for a known one.
        this.dummyHash = passwordEncoder.encode("not-a-real-password-1");
    }

    /** Public self-registration. The role is always PARTICIPANT; callers cannot choose a role. */
    public User register(String fullName, String email, String password) {
        User user = new User(
                UUID.randomUUID(),
                fullName.trim(),
                email.trim().toLowerCase(),
                passwordEncoder.encode(password),
                Role.PARTICIPANT,
                Instant.now());

        if (!repository.saveIfEmailAbsent(user)) {
            throw new DuplicateEmailException();
        }
        return user;
    }

    /** Returns a session token if the credentials are correct, otherwise throws InvalidCredentialsException. */
    public String login(String email, String password) {
        Optional<User> found = repository.findByEmail(email.trim().toLowerCase());
        if (found.isEmpty()) {
            passwordEncoder.matches(password, dummyHash);   // keeps the timing similar
            throw new InvalidCredentialsException();
        }
        User user = found.get();
        if (!passwordEncoder.matches(password, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        return sessionStore.create(user.email());
    }

    public long sessionTtlSeconds() {
        return sessionStore.ttlSeconds();
    }

    /** Finds the user who owns a token, or throws UnauthorizedException (HTTP 401). */
    public User authenticate(String token) {
        return sessionStore.resolveEmail(token)
                .flatMap(repository::findByEmail)
                .orElseThrow(UnauthorizedException::new);
    }

    /** Authenticates, then checks the role. Throws 401 if not logged in, 403 if the role is not allowed. */
    public User requireRole(String token, Role... allowed) {
        User user = authenticate(token);
        for (Role role : allowed) {
            if (role == user.role()) {
                return user;
            }
        }
        throw new ForbiddenException();
    }
}
