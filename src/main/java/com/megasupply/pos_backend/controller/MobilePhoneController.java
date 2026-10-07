package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import com.megasupply.pos_backend.service.MobilePhoneService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // 💡 IMPORT THIS for method-level security
import org.springframework.web.bind.annotation.*;
import com.megasupply.pos_backend.util.SecurityUtils;
import java.util.stream.Collectors;

import java.util.List;

/**
 * REST Controller for managing Mobile Phone inventory operations.
 * Exposes API endpoints for CRUD operations and strictly enforces Role-Based Access Control (RBAC).
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/mobile-phone")
@CrossOrigin
public class MobilePhoneController {

    private final MobilePhoneService mobilePhoneService;

    /**
     * Constructor-based dependency injection for the Mobile Phone Service layer.
     *
     * @param mobilePhoneService Business logic handler for mobile phone operations.
     */
    public MobilePhoneController(MobilePhoneService mobilePhoneService) {
        this.mobilePhoneService = mobilePhoneService;
    }

    /**
     * Endpoint to persist a new mobile phone record into the database.
     * Accessible by authenticated users to support standard inventory management.
     *
     * @param mobilePhoneDTO Data Transfer Object containing the new phone details.
     * @return ResponseEntity with a StandardResponse indicating successful creation.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveMobilePhone(@RequestBody MobilePhoneDTO mobilePhoneDTO) {

        String message = mobilePhoneService.saveMobilePhone(mobilePhoneDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Created", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve the complete catalog of mobile phones.
     * Required for populating the POS billing interface and inventory dashboards.
     *
     * @return ResponseEntity containing a StandardResponse with a list of MobilePhoneDTOs.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllMobilePhones() {

        List<MobilePhoneDTO> mobilePhones = mobilePhoneService.getAllMobilePhones();

        if (!SecurityUtils.isAdmin()) {
            mobilePhones = mobilePhones.stream().map(MobilePhoneDTO::withoutCost).collect(Collectors.toList()); // cashiers must not see costs/profit
        }

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", mobilePhones),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to modify the details of an existing mobile phone.
     * Can be used to update stock quantities or pricing information.
     *
     * @param id The unique database identifier of the phone to update.
     * @param mobilePhoneDTO DTO containing the modified details.
     * @return ResponseEntity indicating a successful update operation.
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateMobilePhone(
            @PathVariable Long id,
            @RequestBody MobilePhoneDTO mobilePhoneDTO) {

        String message = mobilePhoneService.updateMobilePhone(id, mobilePhoneDTO);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to permanently delete a mobile phone record.
     * 💡 SECURITY: Strictly restricted. Only users authenticated with the 'ADMIN' role
     * can execute this endpoint to prevent accidental or malicious data loss.
     *
     * @param id The unique database identifier of the phone to delete.
     * @return ResponseEntity confirming the deletion.
     */
    @PreAuthorize("hasRole('ADMIN')") // 💡 CRITICAL: Method-level security barrier activated here
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteMobilePhone(@PathVariable Long id) {

        String message = mobilePhoneService.deleteMobilePhone(id);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}