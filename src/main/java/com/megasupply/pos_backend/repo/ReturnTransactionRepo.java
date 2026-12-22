package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.ReturnTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnTransactionRepo extends JpaRepository<ReturnTransaction, Long> {

    /** Read all earlier payouts on the locked order when apportioning discounts. */
    List<ReturnTransaction> findByOrderId(Long orderId);

    /** All earlier returns of one item on one order (used to stop over-returning). */
    List<ReturnTransaction> findByOrderIdAndItemIdAndItemType(Long orderId, Long itemId, String itemType);

    /** The 500 most recent returns, newest first (used by the return history screen). */
    List<ReturnTransaction> findTop500ByOrderByReturnDateDesc();
}
