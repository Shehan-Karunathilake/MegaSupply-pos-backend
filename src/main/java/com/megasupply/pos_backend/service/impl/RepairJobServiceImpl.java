package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.RepairJobDTO;
import com.megasupply.pos_backend.entity.RepairJob;
import com.megasupply.pos_backend.repo.RepairJobRepo;
import com.megasupply.pos_backend.service.RepairJobService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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
        // DTO එක Entity අච්චුවට හරවනවා
        RepairJob repairJob = modelMapper.map(repairJobDTO, RepairJob.class);

        // ගබඩාවේ සේව් කරනවා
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
}