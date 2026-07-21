package com.megasupply.pos_backend.dto;

import com.megasupply.pos_backend.entity.enums.RepairStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for Repair Jobs.
 * Acts as the structural payload between the backend REST API and the Angular frontend,
 * ensuring secure, decoupled, and efficient data exchange.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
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

    /**
     * Represents the current lifecycle state of the repair job.
     * Safely transmitted as an Enum to maintain strict type safety across the network.
     */
    private RepairStatus status;

    /**
     * The universally unique identifier (UUID) used for secure, public repair tracking.
     * Crucial for exposing the generated code to the frontend client so it can successfully
     * render the interactive QR code on the thermal receipt.
     */
    private String trackingCode;

}