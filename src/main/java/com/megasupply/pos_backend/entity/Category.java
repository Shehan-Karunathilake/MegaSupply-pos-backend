package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Product Category in the Mega Supply POS System.
 * Examples: Mobile Phones, Accessories, Repair Parts.
 */
@Entity
@Table(name = "categories")
@Data // Generates getters, setters, toString, etc.
@NoArgsConstructor // Generates a no-argument constructor
@AllArgsConstructor // Generates an all-arguments constructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", updatable = false, nullable = false)
    private Long categoryId;

    /**
     * The name of the category. Must be unique to avoid duplicates.
     * Example: "Screen Protectors"
     */
    @Column(name = "category_name", length = 100, nullable = false, unique = true)
    private String categoryName;

    /**
     * A brief description of the items under this category.
     */
    @Column(name = "description", length = 255)
    private String description;

    /**
     * Indicates whether this category is currently active in the system.
     * true = Active, false = Inactive (Soft Delete).
     */
    @Column(name = "is_active", nullable = false)
    private boolean isActive;

}