package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

/**
 * Entity representing a complete customer order transaction.
 * Maps to the 'orders' table in the relational database.
 * Now equipped with total net profit tracking for financial dashboard analytics.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Orders { // 'Order' is a reserved keyword in SQL, hence 'Orders'

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_date")
    private Date orderDate;

    /**
     * The final net amount paid by the customer (After Discounts).
     */
    @Column(name = "total_amount")
    private double totalAmount;

    /**
     * The total discount amount explicitly given for this order.
     */
    @Column(name = "discount_amount")
    private double discountAmount;

    /**
     * 💡 NEW: Aggregated net profit for this entire order.
     * Calculated by summing up the 'lineProfit' of all associated OrderDetails.
     * Defaulted to 0.0 to maintain safety with older database records.
     */
    @Column(name = "total_profit", nullable = false, columnDefinition = "double default 0.0")
    private double totalProfit;

    /**
     * Stores the payment method used for this transaction.
     * Examples: "CASH", "CARD", "BANK_TRANSFER"
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;


    /**
     * Unique id created by the browser for every order. If the same order is sent twice
     * (for example when the offline queue is replayed) the server recognises it and saves it only once.
     * Nullable so that older orders without an id keep working.
     */
    @Column(name = "client_order_id", unique = true, length = 64)
    private String clientOrderId;

    // Null on sales made before points were recorded separately from discounts.
    @Column(name = "points_earned")
    private Integer pointsEarned;

    @Column(name = "points_redeemed")
    private Integer pointsRedeemed;

    // Many orders can belong to a single customer
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // One order can contain multiple line items (devices/accessories)
    @OneToMany(mappedBy = "orders", cascade = CascadeType.ALL)
    private List<OrderDetails> orderDetails;
}