package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for Accessory.
 * Acts as a secure data carrier between the frontend client and the backend service layer,
 * now equipped to transport the supplier buying price for financial logic.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessoryDTO {

    private Long accessoryId;
    private String itemName;
    private String brand;
    private String barcode;

    /**
     * 💡 NEW: Carries the supplier cost price (buying price) input from the frontend.
     */
    private double buyingPrice;

    private double sellingPrice;
    private int stockQuantity;

    // Nested Category DTO to maintain relational data integrity during transfers
    private CategoryDTO category;


    /**
     * Returns a copy of this accessory WITHOUT its buying price (used for cashiers).
     * It never changes the original object, because the original may be stored in the cache.
     */
    public AccessoryDTO withoutCost() {
        AccessoryDTO copy = new AccessoryDTO();
        copy.setAccessoryId(accessoryId);
        copy.setItemName(itemName);
        copy.setBrand(brand);
        copy.setBarcode(barcode);
        copy.setBuyingPrice(0.0);
        copy.setSellingPrice(sellingPrice);
        copy.setStockQuantity(stockQuantity);
        copy.setCategory(category);
        return copy;
    }
}