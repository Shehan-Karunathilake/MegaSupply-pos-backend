package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.repo.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * Custom implementation of UserDetailsService to load user-specific data during the authentication process.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;

    // Constructor injection for UserRepo
    public CustomUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    /**
     * Locates the user based on the exact username.
     *
     * @param username The username identifying the employee whose data is required.
     * @return A fully populated UserDetails record used by Spring Security.
     * @throws UsernameNotFoundException if the user could not be found in the database.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Fetch the user from the database using the provided username (updated from email)
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // 2. Convert the database User entity into a Spring Security User object
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), // Updated to use getUsername()
                user.getPassword(),
                new ArrayList<>()   // Authorities/Roles can be mapped here in the future
        );
    }
}