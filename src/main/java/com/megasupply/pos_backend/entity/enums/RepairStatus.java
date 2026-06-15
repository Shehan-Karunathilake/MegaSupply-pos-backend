package com.megasupply.pos_backend.entity.enums;

/**
 * Enum representing the current lifecycle state of a repair job.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
public enum RepairStatus {
    PENDING,      // Repair is logged but not started
    IN_PROGRESS,  // Technician is currently working on it
    COMPLETED,    // Repair is finished and waiting for customer
    DELIVERED     // Phone has been handed back to the customer
}