package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Customer of the Mega Supply shop.
 * Now upgraded to support the Customer Loyalty Program by tracking accumulated reward points.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id", updatable = false, nullable = false)
    private Long customerId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    /**
     * Customer's mobile number.
     * Marked as unique to prevent duplicate registrations and serve as a reliable primary contact identifier.
     */
    @Column(name = "phone_number", nullable = false, unique = true, length = 15)
    private String phoneNumber;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "email", length = 100)
    private String email;

    /**
     * 💡 NEW: Tracks the accumulated loyalty points for this specific customer.
     * Points are awarded dynamically during the checkout process based on the net transaction amount.
     * Defaults to 0 to prevent null pointer exceptions for newly registered or existing legacy customers.
     */
    @Column(name = "loyalty_points", nullable = false, columnDefinition = "int default 0")
    private int loyaltyPoints;

    // Unrecovered points from refunds. Null on existing accounts means zero.
    @Column(name = "loyalty_debt")
    private Long loyaltyDebt;

}