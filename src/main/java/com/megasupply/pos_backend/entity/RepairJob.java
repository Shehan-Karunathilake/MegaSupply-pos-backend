package com.megasupply.pos_backend.entity;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Mobile Phone Repair Order.
 * Maps to the "repair_jobs" table in the database and holds crucial customer
 * and device information required for servicing and automated notifications.
 * Now integrated with secure UUID tracking for public customer status portals.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "repair_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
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

}