package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for carrying individual cart items (Order Details) from frontend.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsDTO {
    private Long phoneId;
    private int orderQty;
    private double unitPrice;
}