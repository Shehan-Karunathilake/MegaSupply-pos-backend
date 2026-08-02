package com.megasupply.pos_backend.dto;

import lombok.Data;

/**
 * Data Transfer Object for handling incoming return/refund requests from the client.
 */
@Data
public class ReturnRequestDTO {
    private Long orderId;
    private Long itemId;
    private String itemType;
    private int returnedQuantity;
    private double refundAmount;
    private String returnReason;
}