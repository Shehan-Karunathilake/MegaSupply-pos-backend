package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Orders;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrdersRepo extends JpaRepository<Orders, Long> {

    /**
     * Loads an order and locks its row until the transaction ends, so two refunds
     * for the same order cannot run at the same time and over-refund it.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Orders o where o.orderId = :id")
    Optional<Orders> findByIdForUpdate(@Param("id") Long id);


    /** Finds an order that was already saved with this browser-generated id (duplicate detection). */
    Optional<Orders> findByClientOrderId(String clientOrderId);

    /** True if this customer has at least one order (such a customer must not be deleted). */
    boolean existsByCustomer_CustomerId(Long customerId);
}
