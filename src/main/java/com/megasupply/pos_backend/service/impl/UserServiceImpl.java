package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.UserDTO;
import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.repo.UserRepo;
import com.megasupply.pos_backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the User Service for the POS system.
 * Handles core user management operations, ensuring that all sensitive data,
 * such as passwords, are securely encrypted using industry-standard hashing algorithms before persistence.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor-based dependency injection for required repositories, mapping utilities, and security encoders.
     *
     * @param userRepo        The repository handling database operations for users.
     * @param modelMapper     The utility for object mapping between DTOs and Entities.
     * @param passwordEncoder The BCrypt encoder to secure plain-text passwords.
     */
    public UserServiceImpl(UserRepo userRepo, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Persists a new user record into the database.
     * Intercepts the plain text password from the DTO and securely encodes it using BCrypt
     * before persisting the entity, preventing plain-text credential leaks.
     *
     * @param userDTO The data transfer object containing the new user's details.
     * @return A standard success message confirming the secure registration.
     */
    @Override
    public String saveUser(UserDTO userDTO) {
        // 1. Map the incoming DTO directly to the User Entity blueprint
        User user = modelMapper.map(userDTO, User.class);

        // 2. Security Enhancement: Encrypt the plain-text password using BCrypt
        // This replaces the old temporary plain-text storage logic with secure hashing.
        String encryptedPassword = passwordEncoder.encode(userDTO.getPassword());
        user.setPassword(encryptedPassword);

        // 3. Persist the mapped entity to the database securely
        userRepo.save(user);

        return "User Saved Securely!";
    }

    /**
     * Retrieves a comprehensive list of all registered users from the database.
     * Maps the retrieved database entities back into DTOs. Sensitive fields like passwords
     * are safely excluded during this mapping process as they are not present in the UserDTO.
     *
     * @return A list of UserDTOs representing the active system users.
     */
    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepo.findAll();
        List<UserDTO> userDTOList = new ArrayList<>();

        for (User user : users) {
            // The ModelMapper automatically ignores the password field since UserDTO does not contain it,
            // ensuring secure data transfer to the client-side without exposing credentials.
            userDTOList.add(modelMapper.map(user, UserDTO.class));
        }

        return userDTOList;
    }
}