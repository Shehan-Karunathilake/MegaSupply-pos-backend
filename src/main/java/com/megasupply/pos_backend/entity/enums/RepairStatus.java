package com.megasupply.pos_backend.entity.enums;

/**
 * Enum representing the structured lifecycle states of a repair job.
 * These states act as triggers for operational workflows and automated customer SMS notifications.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
public enum RepairStatus {
    PENDING,      // Repair job is logged into the system but diagnostics haven't started.
    IN_PROGRESS,  // Technician is actively diagnosing or repairing the device.
    COMPLETED,    // Repair is successfully finished. (💡 Triggers SMS: "Ready for collection")
    DELIVERED     // Device has been successfully handed back to the customer. (💡 Triggers SMS: "Thank you")
}