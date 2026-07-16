package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Accessory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Accessory data persistence.
 *
 * By extending JpaRepository, this interface automatically inherits standard
 * CRUD (Create, Read, Update, Delete) operations for the Accessory entity
 * from the database without requiring manual SQL implementation.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Repository
public interface AccessoryRepo extends JpaRepository<Accessory, Long> {

    /**
     * Custom derived query method to retrieve accessories with critically low stock.
     *
     * Spring Data JPA automatically parses this method name and translates it into a SQL query:
     * "SELECT * FROM accessories WHERE stock_quantity <= [threshold]"
     *
     * This is primarily utilized by the Dashboard and Inventory services to proactively
     * generate "Low Stock Alerts" when item quantities fall to or below a specified limit.
     *
     * @param threshold The maximum stock quantity to filter by (e.g., 5).
     * @return A list of Accessory entities that meet or fall below the low stock criteria.
     */
    List<Accessory> findByStockQuantityLessThanEqual(Integer threshold);

}