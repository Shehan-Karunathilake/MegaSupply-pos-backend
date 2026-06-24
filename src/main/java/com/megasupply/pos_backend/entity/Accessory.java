package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Mobile Phone Accessory within the system.
 * Maps to the "accessories" table in the relational database.
 * Now includes cost tracking (buying price) to facilitate accurate net profit calculations.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "accessories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Accessory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "accessory_id", updatable = false, nullable = false)
    private Long accessoryId;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName; // Example: 20W Apple Fast Charger

    @Column(name = "brand", length = 50)
    private String brand;

    /**
     * Barcode or SKU for efficient scanning at the POS counter.
     */
    @Column(name = "barcode", unique = true, length = 50)
    private String barcode;

    /**
     * 💡 NEW: The original cost price of the item from the supplier.
     * Crucial for calculating the net profit margin (Selling Price - Buying Price).
     * Set with a default value of 0.0 to prevent application crashes with existing legacy data.
     */
    @Column(name = "buying_price", nullable = false, columnDefinition = "double default 0.0")
    private double buyingPrice;

    /**
     * The final retail price presented to the customer.
     */
    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    // 💡 Many Accessories belong to One Category
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

}