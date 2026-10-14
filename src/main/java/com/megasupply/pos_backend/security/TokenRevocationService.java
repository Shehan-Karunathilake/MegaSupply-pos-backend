package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.RevokedToken;
import com.megasupply.pos_backend.repo.RevokedTokenRepo;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Keeps the list of refresh tokens that were cancelled at logout.
 * The list is stored in the database, so it survives a server restart.
 */
@Service
@Slf4j
public class TokenRevocationService {

    private final RevokedTokenRepo revokedTokenRepo;

    public TokenRevocationService(RevokedTokenRepo revokedTokenRepo) {
        this.revokedTokenRepo = revokedTokenRepo;
    }

    /**
     * Cancels a refresh token. Revoking the same token twice is harmless.
     *
     * @param tokenId   The token's unique id (jti). Ignored when null.
     * @param expiresAt When the token expires on its own. Ignored when null.
     */
    @Transactional
    public void revoke(String tokenId, Date expiresAt) {
        if (tokenId == null || expiresAt == null) {
            return;
        }
        if (!revokedTokenRepo.existsById(tokenId)) {
            revokedTokenRepo.save(new RevokedToken(tokenId, expiresAt.getTime()));
        }
    }

    /** @return true if this token was cancelled at logout. */
    public boolean isRevoked(String tokenId) {
        return tokenId != null && revokedTokenRepo.existsById(tokenId);
    }

    /** Every night at 03:30, forget tokens that have expired on their own (they could not be used anyway). */
    @Scheduled(cron = "0 30 3 * * *")
    @Transactional
    public void purgeExpiredEntries() {
        long removed = revokedTokenRepo.deleteByExpiresAtMillisLessThan(System.currentTimeMillis());
        if (removed > 0) {
            log.info("Removed {} expired entries from the revoked-token list", removed);
        }
    }
}
