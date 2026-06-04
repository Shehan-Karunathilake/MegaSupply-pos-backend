package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Mobile Phone.
 * Used to securely transfer phone data between the frontend and backend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MobilePhoneDTO {

    private Long phoneId;
    private String brand;
    private String model;
    private String imeiNumber;
    private double sellingPrice;
    private int stockQuantity;

    /**
     * Nested DTO! We NEVER put the raw 'Category' entity inside a DTO.
     * We put the 'CategoryDTO' box inside this box. ModelMapper handles this perfectly.
     */
    private CategoryDTO category;
}