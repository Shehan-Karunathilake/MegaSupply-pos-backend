package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.service.AccessoryService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // 💡 NEW: Imported to handle file uploads from the frontend

import java.util.List;

/**
 * REST Controller for managing Accessory-related operations in the Mega Supply POS.
 * Exposes API endpoints for standard CRUD operations and bulk CSV data importation.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/accessory")
@CrossOrigin
public class AccessoryController {

    private final AccessoryService accessoryService;

    /**
     * Constructor for dependency injection of the AccessoryService.
     */
    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveAccessory(@RequestBody AccessoryDTO accessoryDTO) {
        String message = accessoryService.saveAccessory(accessoryDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllAccessories() {
        List<AccessoryDTO> accessories = accessoryService.getAllAccessories();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", accessories),
                HttpStatus.OK
        );
    }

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

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteAccessory(@PathVariable Long id) {
        String message = accessoryService.deleteAccessory(id);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * 💡 NEW: REST endpoint to handle bulk upload of accessories via a CSV file.
     * Receives the file as multipart form data and passes it to the service layer for processing.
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