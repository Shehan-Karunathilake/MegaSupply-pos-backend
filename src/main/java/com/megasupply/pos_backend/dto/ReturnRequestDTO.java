package com.megasupply.pos_backend.dto;

import lombok.Data;

/**
 * Data Transfer Object for handling incoming return/refund requests from the client.
 * The refund amount is deliberately NOT part of the request: the server calculates it.
 */
@Data
public class ReturnRequestDTO {
    private Long orderId;
    private Long itemId;
    private String itemType;
    private int returnedQuantity;
    private String returnReason;
    /** Stable across retries of one return. Optional for older POS clients. */
    private String clientReturnId;
}