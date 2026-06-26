package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Mobile Phone.
 * Acts as a secure data carrier between the frontend client and the backend service layer,
 * now equipped to transport the supplier buying price for financial logic.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MobilePhoneDTO {

    private Long phoneId;
    private String brand;
    private String model;
    private String imeiNumber;

    /**
     * 💡 NEW: Carries the supplier cost price (buying price) input from the frontend.
     */
    private double buyingPrice;

    private double sellingPrice;
    private int stockQuantity;

    /**
     * Nested DTO! We NEVER put the raw 'Category' entity inside a DTO.
     * We put the 'CategoryDTO' box inside this box. ModelMapper handles this perfectly.
     */
    private CategoryDTO category;
}