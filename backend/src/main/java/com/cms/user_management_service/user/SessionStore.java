package com.cms.user_management_service.user;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Keeps login tokens in memory. A token maps to a user's email and expires after 30 minutes.
 * Restarting the server logs everyone out.
 */
@Component
public class SessionStore {

    private record Session(String email, Instant expiresAt) { }

    private static final Duration TTL = Duration.ofMinutes(30);

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String create(String email) {
        Instant now = Instant.now();
        // Remove expired sessions now and then, so the map does not grow forever.
        sessions.values().removeIf(session -> now.isAfter(session.expiresAt()));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(email, now.plus(TTL)));
        return token;
    }

    public Optional<String> resolveEmail(String token) {
        if (token == null) {
            return Optional.empty();
        }
        Session session = sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(session.expiresAt())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.email());
    }

    /** Ends a session on the server (BUG-01). Removing an unknown or already-removed token does nothing. */
    public void remove(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    public long ttlSeconds() {
        return TTL.toSeconds();
    }
}
