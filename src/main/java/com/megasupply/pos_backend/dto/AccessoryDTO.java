package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Accessory.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessoryDTO {

    private Long accessoryId;
    private String itemName;
    private String brand;
    private String barcode;
    private double sellingPrice;
    private int stockQuantity;

    // Nested Category DTO
    private CategoryDTO category;
}