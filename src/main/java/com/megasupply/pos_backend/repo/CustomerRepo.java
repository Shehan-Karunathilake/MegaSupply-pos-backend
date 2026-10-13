package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Long> {

    /**
     * Loads a customer and locks the row until the transaction ends, so the same
     * loyalty points cannot be redeemed by two simultaneous orders.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Customer c where c.customerId = :id")
    Optional<Customer> findByIdForUpdate(@Param("id") Long id);

    /** True if a DIFFERENT customer already uses this phone number (used when editing a customer). */
    boolean existsByPhoneNumberAndCustomerIdNot(String phoneNumber, Long customerId);
}
