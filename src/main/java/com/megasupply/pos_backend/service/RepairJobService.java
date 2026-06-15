package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.RepairJobDTO;
import java.util.List;

public interface RepairJobService {

    String saveRepairJob(RepairJobDTO repairJobDTO);

    List<RepairJobDTO> getAllRepairJobs();

    String updateRepairJob(Long repairId, RepairJobDTO repairJobDTO);

    String deleteRepairJob(Long repairId);
}