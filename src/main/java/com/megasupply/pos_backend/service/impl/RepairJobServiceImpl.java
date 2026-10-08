package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.RepairJobDTO;
import com.megasupply.pos_backend.entity.RepairJob;
import com.megasupply.pos_backend.entity.enums.RepairStatus;
import com.megasupply.pos_backend.repo.RepairJobRepo;
import com.megasupply.pos_backend.service.RepairJobService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import com.megasupply.pos_backend.exception.NotFoundException;
import java.util.UUID; // 💡 NEW: Required for generating secure tracking codes

/**
 * Implementation of the RepairJobService.
 * Handles the core business logic for managing mobile repair operations, state transitions,
 * generating secure public tracking codes, and integrates the automated Mock SMS Notification gateway.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class RepairJobServiceImpl implements RepairJobService {

    private final RepairJobRepo repairJobRepo;
    private final ModelMapper modelMapper;

    public RepairJobServiceImpl(RepairJobRepo repairJobRepo, ModelMapper modelMapper) {
        this.repairJobRepo = repairJobRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveRepairJob(RepairJobDTO repairJobDTO) {
        RepairJob repairJob = modelMapper.map(repairJobDTO, RepairJob.class);

        // Explicitly set the initial state to PENDING for new incoming repair jobs
        if (repairJob.getStatus() == null) {
            repairJob.setStatus(RepairStatus.PENDING);
        }

        // 💡 NEW: Generate a secure, unguessable tracking UUID for the QR code and customer portal.
        // This ensures every repair job has a unique public identifier from the moment of creation.
        repairJob.setTrackingCode(UUID.randomUUID().toString());

        repairJobRepo.save(repairJob);
        return "Repair Job Saved Successfully!";
    }

    @Override
    public List<RepairJobDTO> getAllRepairJobs() {
        List<RepairJob> repairJobs = repairJobRepo.findAll();
        List<RepairJobDTO> repairJobDTOList = new ArrayList<>();

        for (RepairJob job : repairJobs) {
            repairJobDTOList.add(modelMapper.map(job, RepairJobDTO.class));
        }
        return repairJobDTOList;
    }

    @Override
    public String updateRepairJob(Long repairId, RepairJobDTO repairJobDTO) {
        RepairJob existingJob = repairJobRepo.findById(repairId)
                .orElseThrow(() -> new NotFoundException("Repair Job not found with ID: " + repairId));

        // Capture the old status before updating, to detect if a state transition occurred
        RepairStatus previousStatus = existingJob.getStatus();
        RepairStatus newStatus = repairJobDTO.getStatus();

        // Update domain entity fields with the new values
        existingJob.setCustomerName(repairJobDTO.getCustomerName());
        existingJob.setContactNumber(repairJobDTO.getContactNumber());
        existingJob.setDeviceModel(repairJobDTO.getDeviceModel());
        existingJob.setIssueDescription(repairJobDTO.getIssueDescription());
        existingJob.setEstimatedCost(repairJobDTO.getEstimatedCost());
        existingJob.setStatus(newStatus);

        // Persist the updated state to the database
        repairJobRepo.save(existingJob);

        // THE MAGIC: Event-Driven SMS Notification Trigger
        // Only send an SMS if the status actually changed AND it changed to a notify-able state.
        if (previousStatus != newStatus && (newStatus == RepairStatus.COMPLETED || newStatus == RepairStatus.DELIVERED)) {
            sendMockSmsNotification(
                    existingJob.getContactNumber(),
                    existingJob.getCustomerName(),
                    existingJob.getDeviceModel(),
                    newStatus
            );
        }

        return "Repair Job Updated Successfully!";
    }

    @Override
    public String deleteRepairJob(Long repairId) {
        if (!repairJobRepo.existsById(repairId)) {
            throw new NotFoundException("Repair Job not found with ID: " + repairId);
        }
        repairJobRepo.deleteById(repairId);
        return "Repair Job Deleted Successfully!";
    }

    /**
     * HELPER METHOD: Simulates an external SMS Gateway API call.
     * Formats and prints a professional text message to the server console.
     * In a production environment, this method would utilize an API like Twilio or AWS SNS.
     *
     * @param contactNumber The customer's mobile number.
     * @param customerName The customer's registered name.
     * @param deviceModel The specific device being repaired.
     * @param status The newly updated lifecycle status triggering the message.
     */
    private void sendMockSmsNotification(String contactNumber, String customerName, String deviceModel, RepairStatus status) {
        System.out.println("\n=====================================================");
        System.out.println("📨 MOCK SMS GATEWAY - MESSAGE DISPATCHED");
        System.out.println("=====================================================");
        System.out.println("To      : " + contactNumber);

        if (status == RepairStatus.COMPLETED) {
            System.out.println("Message : Dear " + customerName + ", good news! Your device (" + deviceModel + ") repair is now COMPLETED. Please visit MegaSupply to collect it.");
        } else if (status == RepairStatus.DELIVERED) {
            System.out.println("Message : Dear " + customerName + ", your device (" + deviceModel + ") has been successfully DELIVERED. Thank you for choosing MegaSupply!");
        }

        System.out.println("=====================================================\n");
    }
}