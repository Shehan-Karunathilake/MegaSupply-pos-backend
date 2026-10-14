package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.RevokedToken;
import com.megasupply.pos_backend.repo.RevokedTokenRepo;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TokenRevocationService. A fake repository (Mockito) is used, so no database is needed.
 */
class TokenRevocationServiceTest {

    private final RevokedTokenRepo repo = mock(RevokedTokenRepo.class);
    private final TokenRevocationService service = new TokenRevocationService(repo);

    @Test
    void revokeStoresTheTokenIdTogetherWithItsExpiry() {
        when(repo.existsById("abc")).thenReturn(false);

        service.revoke("abc", new Date(5000L));

        verify(repo).save(new RevokedToken("abc", 5000L));
    }

    @Test
    void revokingTheSameTokenTwiceStoresItOnlyOnce() {
        when(repo.existsById("abc")).thenReturn(true);

        service.revoke("abc", new Date(5000L));

        verify(repo, never()).save(any());
    }

    @Test
    void aTokenWithoutAnIdOrExpiryIsIgnored() {
        service.revoke(null, new Date());
        service.revoke("abc", null);

        verify(repo, never()).save(any());
    }

    @Test
    void isRevokedAsksTheRepository() {
        when(repo.existsById("abc")).thenReturn(true);

        assertTrue(service.isRevoked("abc"));
        assertFalse(service.isRevoked("other"));
        assertFalse(service.isRevoked(null));
    }

    @Test
    void purgeDeletesEntriesThatHaveExpiredOnTheirOwn() {
        service.purgeExpiredEntries();

        verify(repo).deleteByExpiresAtMillisLessThan(anyLong());
    }
}
