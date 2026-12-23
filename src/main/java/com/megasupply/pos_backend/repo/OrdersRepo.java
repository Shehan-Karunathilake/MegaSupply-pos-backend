package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Orders;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Pageable;

@Repository
public interface OrdersRepo extends JpaRepository<Orders, Long> {

    /**
     * Loads an order and locks its row until the transaction ends, so two refunds
     * for the same order cannot run at the same time and over-refund it.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Orders o where o.orderId = :id")
    Optional<Orders> findByIdForUpdate(@Param("id") Long id);


    /** Read only the ID so the first managed customer instance is obtained under lock. */
    @Query("select o.customer.customerId from Orders o where o.orderId = :id")
    Optional<Long> findCustomerIdForReturn(@Param("id") Long id);

    /** Finds an order that was already saved with this browser-generated id (duplicate detection). */
    Optional<Orders> findByClientOrderId(String clientOrderId);

    /** True if this customer has at least one order (such a customer must not be deleted). */
    boolean existsByCustomer_CustomerId(Long customerId);

    /**
     * Orders placed from {@code start} (included) up to {@code end} (NOT included), newest first.
     * The Pageable limits how many rows are returned, so a huge range can never overload the server.
     */
    @Query("select o from Orders o where o.orderDate >= :start and o.orderDate < :end order by o.orderDate desc")
    List<Orders> findInDateRange(@Param("start") Date start, @Param("end") Date end, Pageable pageable);

    /** The total profit of every order ever made, summed by the database (0 when there are no orders). */
    @Query("select coalesce(sum(o.totalProfit), 0.0) from Orders o")
    Double sumAllProfit();
}
