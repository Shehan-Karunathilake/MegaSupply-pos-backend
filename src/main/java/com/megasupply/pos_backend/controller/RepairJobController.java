package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.RepairJobDTO;
import com.megasupply.pos_backend.service.RepairJobService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing Repair Job operations.
 *
 * This controller acts as the central API gateway (Base Route: /api/v1/repair-job)
 * for the frontend application to perform CRUD (Create, Read, Update, Delete)
 * operations related to mobile phone repair tickets.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/repair-job")
@CrossOrigin // Allows the Angular frontend to communicate securely with this backend API
public class RepairJobController {

    private final RepairJobService repairJobService;

    /**
     * Constructor-based Dependency Injection.
     * Spring Boot automatically injects the RepairJobService when this controller is instantiated.
     *
     * @param repairJobService The service layer handling the core business logic for repairs.
     */
    public RepairJobController(RepairJobService repairJobService) {
        this.repairJobService = repairJobService;
    }

    /**
     * Endpoint to register a new repair job in the system.
     *
     * Receives the repair job details from the frontend, passes them to the service layer
     * for saving, and returns a success response.
     *
     * @param repairJobDTO The data transfer object containing the new repair job details.
     * @return A standardized HTTP 201 (CREATED) response with a success message.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveRepairJob(@RequestBody RepairJobDTO repairJobDTO) {
        String message = repairJobService.saveRepairJob(repairJobDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve a list of all repair jobs.
     *
     * Fetches all registered repair tickets from the database and sends them back
     * to the client as a list of DTOs.
     *
     * @return A standardized HTTP 200 (OK) response containing the list of repair jobs.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllRepairJobs() {
        List<RepairJobDTO> repairJobs = repairJobService.getAllRepairJobs();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", repairJobs),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to update an existing repair job (e.g., changing its status to 'COMPLETED').
     *
     * Finds the specific repair job using the provided ID in the URL, updates it with
     * the new data from the request body, and saves the changes.
     *
     * @param id The unique identifier of the repair job to be updated.
     * @param repairJobDTO The data transfer object containing the updated information.
     * @return A standardized HTTP 200 (OK) response with a success message.
     */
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

    /**
     * Endpoint to permanently delete a repair job from the system.
     *
     * Identifies the specific repair job using its ID and removes it from the database.
     *
     * @param id The unique identifier of the repair job to be deleted.
     * @return A standardized HTTP 200 (OK) response confirming the deletion.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteRepairJob(@PathVariable Long id) {
        String message = repairJobService.deleteRepairJob(id);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}