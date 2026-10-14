package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RevokedTokenRepo extends JpaRepository<RevokedToken, String> {

    /** Deletes every row whose token has expired on its own. Returns how many rows were deleted. */
    long deleteByExpiresAtMillisLessThan(long timestampMillis);
}
