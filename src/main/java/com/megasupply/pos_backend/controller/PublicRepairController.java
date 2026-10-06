package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.entity.RepairJob;
import com.megasupply.pos_backend.repo.RepairJobRepo;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.megasupply.pos_backend.dto.PublicRepairDTO;
import org.springframework.web.bind.annotation.*;

/**
 * Publicly accessible REST API Controller dedicated to Customer Tracking functionalities.
 * Endpoints within this controller explicitly bypass JWT authentication, allowing customers
 * to track their repair lifecycle statuses strictly via an unguessable cryptographic UUID.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("/api/v1/public")
@CrossOrigin // Allows cross-origin requests from the Angular Frontend seamlessly
public class PublicRepairController {

    private final RepairJobRepo repairJobRepo;

    /**
     * Constructor-based dependency injection for standard Spring best practices.
     * @param repairJobRepo Repository handling database operations for repair jobs.
     */
    public PublicRepairController(RepairJobRepo repairJobRepo) {
        this.repairJobRepo = repairJobRepo;
    }

    /**
     * Endpoint to fetch secure repair details using the UUID tracking code.
     * Designed to be consumed by the public QR code tracking interface.
     *
     * @param trackingCode The unique UUID string associated with the repair job.
     * @return ResponseEntity containing a StandardResponse with the job details or a 404 error.
     */
    @GetMapping("/track-repair/{trackingCode}")
    public ResponseEntity<StandardResponse> trackRepair(@PathVariable String trackingCode) {

        // Attempt to securely retrieve the repair job using the UUID
        RepairJob job = repairJobRepo.findByTrackingCode(trackingCode)
                .orElse(null);

        // Fail securely: If the UUID is invalid or doesn't exist, return a generic 404 Not Found
        if (job == null) {
            return new ResponseEntity<>(
                    new StandardResponse(404, "Invalid or Expired Tracking Code. Repair job not found.", null),
                    HttpStatus.NOT_FOUND
            );
        }

        PublicRepairDTO publicView = new PublicRepairDTO(
                job.getRepairId(),
                job.getCustomerName(),
                job.getDeviceModel(),
                job.getIssueDescription(),
                job.getStatus()
        );

        return new ResponseEntity<>(
                new StandardResponse(200, "Repair job details retrieved securely.", publicView),
                HttpStatus.OK
        );
    }
}