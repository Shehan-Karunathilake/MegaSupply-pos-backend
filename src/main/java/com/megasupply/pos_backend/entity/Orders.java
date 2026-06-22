package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

/**
 * Entity representing a complete customer order.
 * Maps to the 'orders' table in the relational database.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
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
     * 💡 NEW: Stores the payment method used for this transaction.
     * Examples: "CASH", "CARD", "BANK_TRANSFER"
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    // Many orders can belong to a single customer
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // One order can contain multiple line items (devices/accessories)
    @OneToMany(mappedBy = "orders", cascade = CascadeType.ALL)
    private List<OrderDetails> orderDetails;
}