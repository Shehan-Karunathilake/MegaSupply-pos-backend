package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.RepairJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // 💡 NEW: Required for handling potentially null results safely

/**
 * Repository interface for managing RepairJob entities.
 * Extends JpaRepository to inherit standard CRUD operations and pagination capabilities.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Repository
public interface RepairJobRepo extends JpaRepository<RepairJob, Long> {

    /**
     * 💡 NEW: Retrieves a repair job securely using its unguessable UUID tracking code.
     * This custom query method is essential for the public customer tracking portal,
     * allowing customers to check their repair status without needing user authentication.
     * Spring Data JPA automatically implements the SQL query based on this method signature.
     *
     * @param trackingCode The unique UUID string generated during job creation.
     * @return An Optional containing the RepairJob if a match is found, preventing NullPointerExceptions.
     */
    Optional<RepairJob> findByTrackingCode(String trackingCode);

}