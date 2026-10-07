package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.service.AccessoryService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // 💡 IMPORT THIS for method-level security
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.megasupply.pos_backend.util.SecurityUtils;
import java.util.stream.Collectors;

import java.util.List;

/**
 * REST Controller for managing Accessory inventory operations.
 * Exposes API endpoints for CRUD operations, bulk CSV data importation,
 * and strictly enforces Role-Based Access Control (RBAC).
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/accessory")
@CrossOrigin
public class AccessoryController {

    private final AccessoryService accessoryService;

    /**
     * Constructor-based dependency injection for the Accessory Service layer.
     *
     * @param accessoryService Business logic handler for accessory operations.
     */
    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    /**
     * Endpoint to persist a new accessory record into the database.
     *
     * @param accessoryDTO Data Transfer Object containing the new accessory details.
     * @return ResponseEntity with a StandardResponse indicating successful creation.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveAccessory(@RequestBody AccessoryDTO accessoryDTO) {

        String message = accessoryService.saveAccessory(accessoryDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Created", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve the complete catalog of accessories.
     * Required for populating the POS billing interface and inventory dashboards.
     *
     * @return ResponseEntity containing a StandardResponse with a list of AccessoryDTOs.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllAccessories() {

        List<AccessoryDTO> accessories = accessoryService.getAllAccessories();

        if (!SecurityUtils.isAdmin()) {
            accessories = accessories.stream().map(AccessoryDTO::withoutCost).collect(Collectors.toList()); // cashiers must not see costs/profit
        }

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", accessories),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to modify the details of an existing accessory.
     * Can be used to update stock quantities, categories, or pricing information.
     *
     * @param id The unique database identifier of the accessory to update.
     * @param accessoryDTO DTO containing the modified details.
     * @return ResponseEntity indicating a successful update operation.
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateAccessory(
            @PathVariable Long id,
            @RequestBody AccessoryDTO accessoryDTO) {

        String message = accessoryService.updateAccessory(id, accessoryDTO);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to permanently delete an accessory record.
     * 💡 SECURITY: Strictly restricted. Only users authenticated with the 'ADMIN' role
     * can execute this endpoint to prevent accidental or malicious data loss.
     *
     * @param id The unique database identifier of the accessory to delete.
     * @return ResponseEntity confirming the deletion.
     */
    @PreAuthorize("hasRole('ADMIN')") // 💡 CRITICAL: Method-level security barrier activated here
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteAccessory(@PathVariable Long id) {

        String message = accessoryService.deleteAccessory(id);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to handle the bulk upload of accessories via a CSV file.
     * Receives the file as multipart form-data and passes it to the service layer for parsing and processing.
     *
     * @param file The CSV file uploaded from the client side.
     * @return StandardResponse containing the summary message of the bulk import operation.
     */
    @PostMapping("/import")
    public ResponseEntity<StandardResponse> importAccessories(@RequestParam("file") MultipartFile file) {

        String message = accessoryService.bulkImportAccessories(file);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}