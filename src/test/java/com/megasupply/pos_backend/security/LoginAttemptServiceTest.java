package com.megasupply.pos_backend.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain unit tests for LoginAttemptService (no Spring context, no database).
 */
class LoginAttemptServiceTest {

    private final LoginAttemptService service = new LoginAttemptService();

    @Test
    void isBlockedOnlyAfterFiveFailures() {
        String key = service.keyFor("admin", "10.0.0.1");

        for (int i = 0; i < 4; i++) {
            service.recordFailure(key);
        }
        assertFalse(service.isBlocked(key));

        service.recordFailure(key); // the 5th wrong password
        assertTrue(service.isBlocked(key));
    }

    @Test
    void aCorrectPasswordClearsTheCounter() {
        String key = service.keyFor("admin", "10.0.0.1");

        for (int i = 0; i < 4; i++) {
            service.recordFailure(key);
        }
        service.recordSuccess(key);
        service.recordFailure(key); // counting starts again from 1

        assertFalse(service.isBlocked(key));
    }

    @Test
    void otherComputersAreNotAffected() {
        String attacker = service.keyFor("admin", "10.0.0.99");
        String owner = service.keyFor("admin", "10.0.0.1");

        for (int i = 0; i < 5; i++) {
            service.recordFailure(attacker);
        }

        assertTrue(service.isBlocked(attacker));
        assertFalse(service.isBlocked(owner));
    }

    @Test
    void usernameMatchingIgnoresCaseAndSpaces() {
        assertEquals(service.keyFor("Admin ", "10.0.0.1"), service.keyFor("admin", "10.0.0.1"));
    }
}
