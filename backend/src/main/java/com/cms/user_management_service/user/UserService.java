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
    private final LoginAttemptLimiter loginLimiter;
    private final String dummyHash;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder, SessionStore sessionStore,
                       LoginAttemptLimiter loginLimiter) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.sessionStore = sessionStore;
        this.loginLimiter = loginLimiter;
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

    /**
     * Returns a session token if the credentials are correct, otherwise throws InvalidCredentialsException.
     * Throws TooManyLoginAttemptsException while the email is locked after repeated failures (BUG-02).
     */
    public String login(String email, String password) {
        String normalised = email.trim().toLowerCase();
        loginLimiter.checkAllowed(normalised);

        Optional<User> found = repository.findByEmail(normalised);
        if (found.isEmpty()) {
            passwordEncoder.matches(password, dummyHash);   // keeps the timing similar
            loginLimiter.recordFailure(normalised);
            throw new InvalidCredentialsException();
        }
        User user = found.get();
        if (!passwordEncoder.matches(password, user.passwordHash())) {
            loginLimiter.recordFailure(normalised);
            throw new InvalidCredentialsException();
        }
        loginLimiter.recordSuccess(normalised);
        return sessionStore.create(user.email());
    }

    /** Ends the session on the server, so the token stops working immediately (BUG-01). */
    public void logout(String token) {
        sessionStore.remove(token);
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
