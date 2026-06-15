package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.RepairJobDTO;
import com.megasupply.pos_backend.service.RepairJobService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Repair Job operations.
 * Exposes endpoints for managing mobile phone repairs.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/repair-job")
@CrossOrigin
public class RepairJobController {

    private final RepairJobService repairJobService;

    public RepairJobController(RepairJobService repairJobService) {
        this.repairJobService = repairJobService;
    }

    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveRepairJob(@RequestBody RepairJobDTO repairJobDTO) {
        String message = repairJobService.saveRepairJob(repairJobDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllRepairJobs() {
        List<RepairJobDTO> repairJobs = repairJobService.getAllRepairJobs();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", repairJobs),
                HttpStatus.OK
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateRepairJob(
            @PathVariable Long id,
            @RequestBody RepairJobDTO repairJobDTO) {
        String message = repairJobService.updateRepairJob(id, repairJobDTO);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteRepairJob(@PathVariable Long id) {
        String message = repairJobService.deleteRepairJob(id);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}