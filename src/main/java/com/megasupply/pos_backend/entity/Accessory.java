package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Mobile Phone Accessory (Cases, Chargers, etc.).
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
     * Barcode or SKU for scanning at the counter.
     */
    @Column(name = "barcode", unique = true, length = 50)
    private String barcode;

    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    // 💡 Many Accessories belong to One Category
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

}