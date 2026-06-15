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

/**
 * Implementation of the RepairJobService.
 * Handles the business logic for managing mobile repair operations and state transitions.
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

        // 💡 THE MAGIC: If a new phone is added, explicitly set its status to PENDING
        if (repairJob.getStatus() == null) {
            repairJob.setStatus(RepairStatus.PENDING);
        }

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
                .orElseThrow(() -> new RuntimeException("Repair Job not found with ID: " + repairId));

        // Update details including the new status (e.g., changing from PENDING to COMPLETED)
        existingJob.setCustomerName(repairJobDTO.getCustomerName());
        existingJob.setContactNumber(repairJobDTO.getContactNumber());
        existingJob.setDeviceModel(repairJobDTO.getDeviceModel());
        existingJob.setIssueDescription(repairJobDTO.getIssueDescription());
        existingJob.setEstimatedCost(repairJobDTO.getEstimatedCost());
        existingJob.setStatus(repairJobDTO.getStatus());

        repairJobRepo.save(existingJob);
        return "Repair Job Updated Successfully!";
    }

    @Override
    public String deleteRepairJob(Long repairId) {
        if (!repairJobRepo.existsById(repairId)) {
            throw new RuntimeException("Repair Job not found with ID: " + repairId);
        }
        repairJobRepo.deleteById(repairId);
        return "Repair Job Deleted Successfully!";
    }
}