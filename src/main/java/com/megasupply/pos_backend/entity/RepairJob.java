package com.megasupply.pos_backend.entity;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Mobile Phone Repair Order.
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

    @Column(name = "contact_number", nullable = false, length = 15)
    private String contactNumber;

    @Column(name = "device_model", nullable = false, length = 100)
    private String deviceModel; // Example: iPhone 11 Pro Display

    @Column(name = "issue_description", nullable = false, length = 500)
    private String issueDescription; // Example: "Display is totally broken, touch not working"

    @Column(name = "estimated_cost")
    private double estimatedCost;

    /**
     * 💡 Using the Enum here!
     * @Enumerated(EnumType.STRING) saves the word (e.g., "RECEIVED") in the database,
     * instead of a number like 0 or 1. This is much safer and readable.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RepairStatus status;

}