package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing a complete order transaction.
 * This payload is used to transfer order data between the client and server,
 * including necessary metadata for displaying order history.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDTO {

    /**
     * The unique identifier for the order.
     * Primarily used when retrieving order history from the backend.
     */
    private Long orderId;

    /**
     * The timestamp indicating when the order was placed.
     * Essential for displaying transaction history logs.
     */
    private Date orderDate;

    /**
     * The unique identifier of the customer who placed the order.
     * Extracted as a flat ID to simplify the JSON payload structure during checkout.
     */
    private Long customerId;

    /**
     * The calculated grand total amount for the entire order.
     */
    private double totalAmount;

    /**
     * A collection of individual items (devices/accessories) included in this order.
     */
    private List<OrderDetailsDTO> orderDetails;
}