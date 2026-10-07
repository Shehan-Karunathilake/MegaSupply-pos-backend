package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.MobilePhone;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MobilePhoneRepo extends JpaRepository<MobilePhone, Long> {

    List<MobilePhone> findByStockQuantityLessThanEqual(Integer threshold);

    /** Loads a phone and locks its row until the transaction ends, so two sales cannot take the same last unit. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from MobilePhone p where p.phoneId = :id")
    Optional<MobilePhone> findByIdForUpdate(@Param("id") Long id);
}