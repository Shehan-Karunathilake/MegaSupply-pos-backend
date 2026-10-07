package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Accessory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessoryRepo extends JpaRepository<Accessory, Long> {

    List<Accessory> findByStockQuantityLessThanEqual(Integer threshold);

    /** Loads an accessory and locks its row until the transaction ends, so two sales cannot take the same last unit. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Accessory a where a.accessoryId = :id")
    Optional<Accessory> findByIdForUpdate(@Param("id") Long id);

    /** True if an accessory already uses this barcode (used to keep generated barcodes unique). */
    boolean existsByBarcode(String barcode);
}