package com.megasupply.pos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * An order that was taken while the shop was offline and then REFUSED by the server (for example because the
 * discount was too large or stock had run out). The goods have usually already been handed over, so the order is
 * kept here for a manager to review, retry or dismiss. It lives in the database, not in one browser.
 */
@Entity
@Table(name = "rejected_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class RejectedOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rejected_id", updatable = false, nullable = false)
    private Long rejectedId;

    /** The order's unique id from the browser. The same order is never stored twice. */
    @Column(name = "client_order_id", length = 64, nullable = false, unique = true)
    private String clientOrderId;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "total_amount")
    private double totalAmount;

    /** Why the server refused the order. */
    @Column(name = "reason", length = 500)
    private String reason;

    /** The complete order as JSON, so it can be sent again unchanged. */
    @Lob
    @Column(name = "order_json", nullable = false)
    private String orderJson;

    /** PENDING (needs attention), RESOLVED (saved afterwards) or DISMISSED (an administrator gave up on it). */
    @Column(name = "status", length = 20, nullable = false)
    private String status = "PENDING";

    @CreatedBy
    @Column(name = "reported_by", updatable = false)
    private String reportedBy;

    @CreatedDate
    @Column(name = "reported_at", updatable = false)
    private LocalDateTime reportedAt;

    @Column(name = "resolved_by")
    private String resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
}
