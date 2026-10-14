package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A refused offline order as shown on the review screen.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RejectedOrderDTO {
    private Long rejectedId;
    private String clientOrderId;
    private Long customerId;
    private double totalAmount;
    private String reason;
    private String orderJson;
    private String status;
    private String reportedBy;
    private LocalDateTime reportedAt;
    private String resolvedBy;
    private LocalDateTime resolvedAt;
}
