package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * DTO for carrying the complete Order and its associated items from frontend.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDTO {
    private Long customerId;
    private double totalAmount;
    private List<OrderDetailsDTO> orderDetails;
}