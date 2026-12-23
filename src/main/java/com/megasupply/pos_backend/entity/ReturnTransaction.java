package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entity class representing a Return Transaction (Refund) in the POS system.
 * Maps to the "return_transactions" table to maintain a strict financial ledger
 * of refunded items, acting as a digital credit note.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "return_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Audited
public class ReturnTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_id", updatable = false, nullable = false)
    private Long returnId;

    /**
     * The ID of the original order associated with this return.
     */
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    /**
     * The specific item ID (e.g., MobilePhone ID or Accessory ID) being returned.
     */
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "item_type", nullable = false, length = 50)
    private String itemType; // Example: "MOBILE_PHONE" or "ACCESSORY"

    @Column(name = "returned_quantity", nullable = false)
    private int returnedQuantity;

    /**
     * The total amount refunded to the customer for this specific return.
     * Logged as a positive value here, but deducted from the daily revenue analytics.
     */
    @Column(name = "refund_amount", nullable = false)
    private double refundAmount;

    @Column(name = "return_reason", length = 255)
    private String returnReason;

    // Scoped to the order. The service serializes writes under its order lock.
    @Column(name = "client_return_id", length = 64)
    private String clientReturnId;

    // Actual deltas, including zero. Null means the sale needs manual loyalty review.
    @Column(name = "points_reversed")
    private Integer pointsReversed;

    @Column(name = "points_restored")
    private Integer pointsRestored;

    // ==========================================
    // AUDITING FIELDS (Automatically managed)
    // ==========================================

    @CreatedBy
    @Column(name = "processed_by", updatable = false)
    private String processedBy; // Cashier who processed the return

    @CreatedDate
    @Column(name = "return_date", updatable = false)
    private LocalDateTime returnDate;
}