package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing a complete order transaction.
 * This payload securely transfers order data, applied discounts, payment methods,
 * and now financial profit metrics between the client and server.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDTO {

    /** The unique identifier for the order. */
    private Long orderId;

    /** The timestamp indicating when the order was placed. */
    private Date orderDate;

    /** The unique identifier of the customer who placed the order. */
    private Long customerId;

    /** The finalized net total amount to be paid by the customer. */
    private double totalAmount;

    /** The total discount value applied to this specific order. */
    private double discountAmount;

    /**
     * 💡 NEW: Transports the calculated net profit of the order to the frontend.
     * Crucial for rendering real-time financial analytics on the dashboard.
     */
    private double totalProfit;

    /**
     * The payment method used for this transaction.
     * Expected values: "CASH", "CARD", "BANK_TRANSFER"
     */
    private String paymentMethod;

    /** A collection of individual items (devices/accessories) included in this order. */
    private List<OrderDetailsDTO> orderDetails;
}