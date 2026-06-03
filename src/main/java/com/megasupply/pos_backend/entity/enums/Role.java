package com.megasupply.pos_backend.entity.enums;

/**
 * Enum defining the access levels (Roles) for the employees in the system.
 * This is the foundation of our unbreakable JWT Security.
 */
public enum Role {
    ADMIN,   // The shop owner/manager with full system access
    CASHIER  // Regular employee who can only manage sales and repairs
}