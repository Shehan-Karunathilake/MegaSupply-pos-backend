package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing the detailed line items within a specific order.
 * Maps to the 'order_details' table in the relational database.
 * Supports dynamic routing by allowing relationships to either a MobilePhone or an Accessory.
 * Now includes isolated profit tracking per line item.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "order_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")
    private Long orderDetailId;

    /**
     * The parent order this detail record belongs to.
     * Many details can belong to one single order.
     */
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Orders orders;

    /**
     * The mobile phone associated with this specific order line.
     * Explicitly set to nullable = true because the line item might be an accessory instead.
     */
    @ManyToOne
    @JoinColumn(name = "phone_id", nullable = true)
    private MobilePhone mobilePhone;

    /**
     * The accessory associated with this specific order line.
     * Explicitly set to nullable = true because the line item might be a mobile phone instead.
     */
    @ManyToOne
    @JoinColumn(name = "accessory_id", nullable = true)
    private Accessory accessory;

    /**
     * The requested quantity of the item for this specific transaction.
     */
    @Column(name = "order_qty", nullable = false)
    private int orderQty;

    /**
     * The frozen selling price of a single unit at the exact time of the order creation.
     */
    @Column(name = "unit_price", nullable = false)
    private double unitPrice;

    /**
     * 💡 NEW: The net profit generated exclusively by this specific order line.
     * Formula: (unitPrice - itemBuyingPrice) * orderQty
     * Saved statically at the time of purchase to preserve historical financial accuracy
     * even if the base item's cost changes in the future.
     */
    @Column(name = "line_profit", nullable = false, columnDefinition = "double default 0.0")
    private double lineProfit;
}