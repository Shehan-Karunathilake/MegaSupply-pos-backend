package com.megasupply.pos_backend.entity;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entity class representing a Mobile Phone Repair Order.
 * Maps to the "repair_jobs" table in the database and holds crucial customer
 * and device information required for servicing and automated notifications.
 * Integrated with secure UUID tracking for public customer status portals.
 * Features JPA Auditing and Hibernate Envers integration for strict historical data tracking.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "repair_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class) // Enables automatic population of auditing fields
@Audited // Instructs Envers to track historical changes and maintain a 'repair_jobs_aud' table
public class RepairJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "repair_id", updatable = false, nullable = false)
    private Long repairId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    /**
     * Essential for the automated SMS Gateway integration.
     * Stores the customer's mobile number to dispatch status updates.
     */
    @Column(name = "contact_number", nullable = false, length = 15)
    private String contactNumber;

    @Column(name = "device_model", nullable = false, length = 100)
    private String deviceModel; // Example: iPhone 11 Pro Display

    @Column(name = "issue_description", nullable = false, length = 500)
    private String issueDescription; // Example: "Display is totally broken, touch not working"

    @Column(name = "estimated_cost")
    private double estimatedCost;

    /**
     * Defines the current lifecycle state of the repair job.
     * Persisted as a readable String (e.g., "COMPLETED") via @Enumerated annotation
     * to maintain database readability and strict type safety.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RepairStatus status;

    /**
     * A secure, unguessable Universally Unique Identifier (UUID) generated for each repair job.
     * This acts as the public tracking code for customers to view their repair status via QR code without authentication.
     */
    @Column(name = "tracking_code", unique = true, updatable = false)
    private String trackingCode;

    // ==========================================
    // AUDITING FIELDS (Automatically managed)
    // ==========================================

    /**
     * Captures the username of the entity creator.
     */
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    /**
     * Captures the precise timestamp of entity creation.
     */
    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    /**
     * Captures the username of the last modifier.
     */
    @LastModifiedBy
    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    /**
     * Captures the precise timestamp of the last modification.
     */
    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

}