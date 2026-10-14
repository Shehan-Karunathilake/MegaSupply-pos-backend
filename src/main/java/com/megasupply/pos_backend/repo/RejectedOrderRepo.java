package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.RejectedOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RejectedOrderRepo extends JpaRepository<RejectedOrder, Long> {

    /** Finds a refused order by the id the browser gave it (duplicate detection). */
    Optional<RejectedOrder> findByClientOrderId(String clientOrderId);

    /** All refused orders with the given status, newest first. */
    List<RejectedOrder> findByStatusOrderByReportedAtDesc(String status);
}
