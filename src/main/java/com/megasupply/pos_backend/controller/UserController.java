package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.UserDTO;
import com.megasupply.pos_backend.service.UserService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing User (Employee/System User) operations.
 *
 * This controller acts as the central API gateway (Base Route: /api/v1/user)
 * for the frontend application to handle user registration and retrieval,
 * supporting role-based access functionalities within the POS system.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/user")
@CrossOrigin // Allows the Angular frontend to communicate securely with this backend API
public class UserController {

    private final UserService userService;

    /**
     * Constructor-based Dependency Injection for the UserService.
     * Spring Boot automatically injects the required service instance when this controller is created.
     *
     * @param userService The service layer handling core business logic for user management.
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Endpoint to register a new user/employee in the system.
     *
     * Receives user details (including roles and credentials) from the frontend,
     * passes them to the service layer for processing and secure storage,
     * and returns a success response.
     *
     * @param userDTO The data transfer object containing the new user's details.
     * @return A standardized HTTP 201 (CREATED) response with a success message.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveUser(@RequestBody UserDTO userDTO) {
        String message = userService.saveUser(userDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve a list of all registered users in the system.
     *
     * Fetches all user records from the database and sends them back
     * to the client as a list of DTOs, ensuring internal entity structures
     * and sensitive data are properly mapped and protected.
     *
     * @return A standardized HTTP 200 (OK) response containing the list of all users.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", users),
                HttpStatus.OK
        );
    }
}