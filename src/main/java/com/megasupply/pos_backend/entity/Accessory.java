package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entity class representing a Mobile Phone Accessory within the system.
 * Maps to the "accessories" table in the relational database.
 * Integrates cost tracking (buying price) to facilitate accurate net profit calculations.
 * Features JPA Auditing and Hibernate Envers integration for strict historical data tracking.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "accessories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class) // Enables automatic population of auditing fields
@Audited // Instructs Envers to track historical changes and maintain an 'accessories_aud' table
public class Accessory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "accessory_id", updatable = false, nullable = false)
    private Long accessoryId;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName; // Example: 20W Apple Fast Charger

    @Column(name = "brand", length = 50)
    private String brand;

    /**
     * Barcode or SKU for efficient scanning at the POS counter.
     */
    @Column(name = "barcode", unique = true, length = 50)
    private String barcode;

    /**
     * The original cost price of the item from the supplier.
     * Crucial for calculating the net profit margin (Selling Price - Buying Price).
     * Set with a default value of 0.0 to prevent application crashes with existing legacy data.
     */
    @Column(name = "buying_price", nullable = false, columnDefinition = "double default 0.0")
    private double buyingPrice;

    /**
     * The final retail price presented to the customer.
     */
    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    /**
     * The Many-to-One mapping linking this accessory to the 'categories' table.
     * Excluded from Envers auditing to prevent MappingExceptions,
     * as the Category entity itself is not currently marked for auditing.
     */
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // ==========================================
    // AUDITING FIELDS (Automatically managed)
    // ==========================================

    /**
     * Captures the username of the entity creator.
     */
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    /**
     * Captures the precise timestamp of entity creation.
     */
    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    /**
     * Captures the username of the last modifier.
     */
    @LastModifiedBy
    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    /**
     * Captures the precise timestamp of the last modification.
     */
    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

}