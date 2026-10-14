package com.megasupply.pos_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * What the browser sends when the server has refused an offline order: the order itself (as JSON) and why.
 */
@Data
public class RejectedOrderRequestDTO {

    @NotBlank(message = "clientOrderId is required.")
    @Size(max = 64, message = "clientOrderId must be 64 characters or fewer.")
    private String clientOrderId;

    private Long customerId;

    private double totalAmount;

    @Size(max = 2000, message = "The reason is too long.")
    private String reason;

    @NotBlank(message = "The order data is required.")
    @Size(max = 100000, message = "The order data is too large.")
    private String orderJson;
}
