package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.CustomerDTO;
import com.megasupply.pos_backend.service.CustomerService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * REST Controller responsible for handling all HTTP requests related to Customer operations.
 *
 * This controller acts as the API endpoint gateway (Base Route: /api/v1/customer) for the frontend
 * client to interact with customer data, providing a standardized communication layer.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/customer")
@CrossOrigin // Allows cross-origin requests from the Angular frontend application
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Constructor-based Dependency Injection for the CustomerService.
     * Spring Boot automatically provides the required service instance when this controller is created.
     *
     * @param customerService The business logic layer for customer operations.
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Endpoint to register a new customer in the POS system.
     *
     * Accepts a JSON payload from the frontend, maps it to a CustomerDTO, and forwards it
     * to the service layer for database persistence.
     *
     * @param customerDTO The data transfer object containing the new customer's details.
     * @return A standardized HTTP 201 (CREATED) response containing a success message.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        String message = customerService.saveCustomer(customerDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve the complete list of registered customers.
     *
     * Requests data from the service layer and returns it as a collection of DTOs,
     * ensuring that internal database entities are never exposed directly to the client.
     *
     * @return A standardized HTTP 200 (OK) response containing the list of all customers.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllCustomers() {
        List<CustomerDTO> customers = customerService.getAllCustomers();

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", customers),
                HttpStatus.OK
        );
    }


    /**
     * Updates a customer's contact details (loyalty points are never changed here).
     * Mapped to PUT /api/v1/customer/update/{customerId}. Open to every logged-in user.
     */
    @PutMapping("/update/{customerId}")
    public ResponseEntity<StandardResponse> updateCustomer(@PathVariable Long customerId,
                                                           @Valid @RequestBody CustomerDTO customerDTO) {
        String message = customerService.updateCustomer(customerId, customerDTO);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Deletes a customer who has no orders. Administrators only.
     * Mapped to DELETE /api/v1/customer/delete/{customerId}
     */
    @DeleteMapping("/delete/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StandardResponse> deleteCustomer(@PathVariable Long customerId) {
        String message = customerService.deleteCustomer(customerId);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}
