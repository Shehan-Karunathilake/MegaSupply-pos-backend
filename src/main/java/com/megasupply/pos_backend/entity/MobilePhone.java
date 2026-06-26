package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Mobile Phone in the inventory.
 * Maps to the "mobile_phones" table in the relational database.
 * Now includes cost tracking (buying price) to facilitate accurate net profit calculations.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "mobile_phones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MobilePhone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "phone_id", updatable = false, nullable = false)
    private Long phoneId;

    @Column(name = "brand", nullable = false, length = 50)
    private String brand; // Example: Apple, Samsung

    @Column(name = "model", nullable = false, length = 100)
    private String model; // Example: iPhone 15 Pro, Galaxy S24 Ultra

    /**
     * Every phone has a unique IMEI number.
     * unique = true ensures no two phones can have the same IMEI in the database.
     */
    @Column(name = "imei_number", unique = true, nullable = false, length = 20)
    private String imeiNumber;

    /**
     * 💡 NEW: The original cost price of the mobile phone from the supplier.
     * Crucial for calculating the net profit margin (Selling Price - Buying Price).
     * Set with a default value of 0.0 to prevent application crashes with existing legacy data.
     */
    @Column(name = "buying_price", nullable = false, columnDefinition = "double default 0.0")
    private double buyingPrice;

    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    /**
     * 💡 THE MAGIC LINK: Many Phones belong to One Category.
     * This creates a foreign key linking this phone to the 'categories' table.
     */
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

}