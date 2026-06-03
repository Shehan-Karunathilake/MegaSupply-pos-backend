package com.megasupply.pos_backend.entity;

import com.megasupply.pos_backend.entity.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing an Employee/User in the Mega Supply POS System.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", updatable = false, nullable = false)
    private Long userId;

    /**
     * The login username. Must be unique for every employee.
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * The encrypted password. NEVER store plain text passwords!
     */
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * The employee's actual full name.
     */
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * The access level of the user (ADMIN or CASHIER).
     * Saved as a readable String in the database.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    /**
     * If an employee leaves the shop, we set this to false instead of deleting their record.
     */
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

}