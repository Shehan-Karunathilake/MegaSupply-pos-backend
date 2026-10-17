package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.entity.enums.Role;
import com.megasupply.pos_backend.repo.UserRepo;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AdminBootstrap. A fake repository (Mockito) is used, so no database is needed.
 */
class AdminBootstrapTest {

    private final UserRepo userRepo = mock(UserRepo.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void createsTheFirstAdministratorOnAnEmptyDatabase() throws Exception {
        when(userRepo.count()).thenReturn(0L);

        new AdminBootstrap(userRepo, encoder, "boss", "a-strong-password").run(null);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(saved.capture());
        assertEquals("boss", saved.getValue().getUsername());
        assertEquals(Role.ADMIN, saved.getValue().getRole());
        assertTrue(saved.getValue().isActive());
        assertNotEquals("a-strong-password", saved.getValue().getPassword()); // stored as a hash
        assertTrue(encoder.matches("a-strong-password", saved.getValue().getPassword()));
    }

    @Test
    void doesNothingWhenUsersAlreadyExist() throws Exception {
        when(userRepo.count()).thenReturn(3L);

        new AdminBootstrap(userRepo, encoder, "boss", "a-strong-password").run(null);

        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void doesNothingWhenNoCredentialsAreConfigured() throws Exception {
        when(userRepo.count()).thenReturn(0L);

        new AdminBootstrap(userRepo, encoder, "", "").run(null);

        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void refusesAPasswordShorterThanEightCharacters() throws Exception {
        when(userRepo.count()).thenReturn(0L);

        new AdminBootstrap(userRepo, encoder, "boss", "short").run(null);

        verify(userRepo, never()).save(any(User.class));
    }
}
