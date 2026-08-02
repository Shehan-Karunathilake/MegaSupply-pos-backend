package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.ReturnTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing ReturnTransaction entities.
 */
@Repository
public interface ReturnTransactionRepo extends JpaRepository<ReturnTransaction, Long> {
}