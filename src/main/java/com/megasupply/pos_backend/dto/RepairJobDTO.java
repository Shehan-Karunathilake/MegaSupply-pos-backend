package com.megasupply.pos_backend.dto;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Repair Job.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairJobDTO {

    private Long repairId;
    private String customerName;
    private String contactNumber;
    private String deviceModel;
    private String issueDescription;
    private double estimatedCost;

    // We can safely use Enums in DTOs
    private RepairStatus status;

}