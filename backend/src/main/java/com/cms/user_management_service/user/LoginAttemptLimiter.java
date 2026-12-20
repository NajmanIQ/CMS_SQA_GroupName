package com.cms.user_management_service.user;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Slows down password guessing (BUG-02). After MAX_FAILURES wrong passwords for the same email
 * within WINDOW, that email cannot log in for LOCK_TIME, even with the correct password.
 * The same rule applies to unknown emails, so the response never reveals whether an account exists.
 * State is kept in memory, so a server restart clears it.
 */
@Component
public class LoginAttemptLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);
    static final Duration LOCK_TIME = Duration.ofMinutes(5);

    private record Attempts(int failures, Instant windowStart, Instant lockedUntil) { }

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    /** Throws TooManyLoginAttemptsException if this email is currently locked. */
    public void checkAllowed(String email) {
        Attempts current = attempts.get(email);
        Instant now = Instant.now();
        if (current != null && current.lockedUntil() != null && now.isBefore(current.lockedUntil())) {
            throw new TooManyLoginAttemptsException(Duration.between(now, current.lockedUntil()).toSeconds());
        }
    }

    public void recordFailure(String email) {
        Instant now = Instant.now();
        // Forget old entries now and then, so the map does not grow forever.
        attempts.values().removeIf(a -> now.isAfter(a.windowStart().plus(WINDOW))
                && (a.lockedUntil() == null || now.isAfter(a.lockedUntil())));

        attempts.compute(email, (key, old) -> {
            if (old == null || now.isAfter(old.windowStart().plus(WINDOW))
                    || (old.lockedUntil() != null && now.isAfter(old.lockedUntil()))) {
                old = new Attempts(0, now, null);
            }
            int failures = old.failures() + 1;
            Instant lockedUntil = failures >= MAX_FAILURES ? now.plus(LOCK_TIME) : null;
            return new Attempts(failures, old.windowStart(), lockedUntil);
        });
    }

    public void recordSuccess(String email) {
        attempts.remove(email);
    }
}
