package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing a complete order transaction.
 * This payload securely transfers order data, applied discounts, payment methods,
 * and financial profit metrics between the client and server.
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
     * 💡 FIXED: Changed primitive 'double' to wrapper class 'Double'.
     * This ensures safe JSON deserialization and prevents HttpMessageNotReadableException
     * if the frontend temporarily sends a null value for totalProfit during checkout.
     */
    private Double totalProfit;

    /**
     * The payment method used for this transaction.
     * Expected values: "CASH", "CARD", "BANK_TRANSFER"
     */
    private String paymentMethod;



    /** A collection of individual items (devices/accessories) included in this order. */
    private List<OrderDetailsDTO> orderDetails;


    /**
     * Loyalty points the customer wants to redeem on this order (1 point = Rs. 1 of discount).
     * The server re-checks the balance and deducts the points; the discount sent in
     * 'discountAmount' must be at least as large as the redeemed value.
     */
    private int loyaltyPointsRedeemed;
}