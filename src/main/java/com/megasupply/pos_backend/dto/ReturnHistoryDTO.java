package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * One line of the return history: what was returned, how much was refunded, who processed it and when.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnHistoryDTO {
    private Long returnId;
    private Long orderId;
    private Long itemId;
    private String itemType;
    private int returnedQuantity;
    private double refundAmount;
    private String returnReason;
    private String processedBy;
    private LocalDateTime returnDate;
}
