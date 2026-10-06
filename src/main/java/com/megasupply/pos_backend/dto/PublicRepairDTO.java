package com.megasupply.pos_backend.dto;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal view of a repair job for the public tracking page.
 * Deliberately excludes the contact number, cost and audit fields.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicRepairDTO {
    private Long repairId;
    private String customerName;
    private String deviceModel;
    private String issueDescription;
    private RepairStatus status;
}