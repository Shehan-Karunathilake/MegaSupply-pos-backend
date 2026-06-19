package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsDTO {

    private Long orderDetailId;
    private Long orderId;

    private Long phoneId;
    private Long accessoryId;

    private int orderQty;
    private double unitPrice;
}