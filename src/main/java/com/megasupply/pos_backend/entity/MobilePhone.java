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
 * Entity class representing a Mobile Phone in the inventory.
 * Maps to the "mobile_phones" table in the relational database.
 * Integrates cost tracking (buying price) to facilitate accurate net profit calculations.
 * Features JPA Auditing and Hibernate Envers integration for strict historical data tracking.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Entity
@Table(name = "mobile_phones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class) // Enables automatic population of auditing fields
@Audited // Instructs Envers to track historical changes and maintain a 'mobile_phones_aud' table
public class MobilePhone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "phone_id", updatable = false, nullable = false)
    private Long phoneId;

    @Column(name = "brand", nullable = false, length = 50)
    private String brand; // Example: Apple, Samsung

    @Column(name = "model", nullable = false, length = 100)
    private String model; // Example: iPhone 15 Pro, Galaxy S24 Ultra

    /**
     * Every phone has a unique IMEI number.
     * unique = true ensures no two phones can have the same IMEI in the database.
     */
    @Column(name = "imei_number", unique = true, nullable = false, length = 20)
    private String imeiNumber;

    /**
     * The original cost price of the mobile phone from the supplier.
     * Crucial for calculating the net profit margin (Selling Price - Buying Price).
     * Set with a default value of 0.0 to prevent application crashes with existing legacy data.
     */
    @Column(name = "buying_price", nullable = false, columnDefinition = "double default 0.0")
    private double buyingPrice;

    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    /**
     * The Many-to-One mapping linking this phone to the 'categories' table.
     * 💡 NEW: Excluded from Envers auditing to prevent MappingExceptions,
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