package com.megasupply.pos_backend.security;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Slows down password guessing. After 5 wrong passwords for the same username from the same
 * computer (IP address), further logins from that combination are refused for 15 minutes.
 * The counters live in memory, so they reset when the server restarts.
 *
 * The key is "username + IP address", so a stranger who keeps failing cannot lock the real
 * owner out from a different computer.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MS = 15L * 60 * 1000;

    /** Safety limit so an attacker trying thousands of random usernames cannot fill the memory. */
    private static final int MAX_TRACKED_KEYS = 10_000;

    private static final class Attempt {
        volatile int failures;
        volatile long lastFailureAt;
        volatile long lockedUntil;
    }

    private final ConcurrentHashMap<String, Attempt> attempts = new ConcurrentHashMap<>();

    /** Builds the key that identifies "this username from this computer". */
    public String keyFor(String username, String ipAddress) {
        String name = username == null ? "" : username.trim().toLowerCase();
        return name + "|" + (ipAddress == null ? "" : ipAddress);
    }

    /** @return true while this key is locked out. */
    public boolean isBlocked(String key) {
        Attempt attempt = attempts.get(key);
        return attempt != null && attempt.lockedUntil > System.currentTimeMillis();
    }

    /** Counts one wrong password. The 5th one in a row starts the 15-minute lock. */
    public void recordFailure(String key) {
        long now = System.currentTimeMillis();

        // Forget old entries if the table grows too big
        if (attempts.size() > MAX_TRACKED_KEYS) {
            attempts.entrySet().removeIf(entry -> now - entry.getValue().lastFailureAt > LOCK_DURATION_MS);
        }

        attempts.compute(key, (k, existing) -> {
            // Start counting again if the last failure was long ago
            Attempt attempt = (existing == null || now - existing.lastFailureAt > LOCK_DURATION_MS)
                    ? new Attempt()
                    : existing;

            attempt.failures++;
            attempt.lastFailureAt = now;
            if (attempt.failures >= MAX_FAILED_ATTEMPTS) {
                attempt.lockedUntil = now + LOCK_DURATION_MS;
            }
            return attempt;
        });
    }

    /** A correct password clears the counter. */
    public void recordSuccess(String key) {
        attempts.remove(key);
    }
}
