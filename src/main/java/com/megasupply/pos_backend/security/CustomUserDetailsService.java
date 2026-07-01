package com.megasupply.pos_backend.security;

import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.repo.UserRepo;
import org.springframework.security.core.authority.SimpleGrantedAuthority; // 💡 IMPORT THIS
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections; // 💡 IMPORT THIS

/**
 * Custom implementation of UserDetailsService to load user-specific data during the authentication process.
 * Now upgraded to support Role-Based Access Control (RBAC).
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;

    public CustomUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Fetch the user from the database using the provided username
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // 2. Convert our custom 'Role' enum into a Spring Security 'GrantedAuthority'
        // Spring Security strictly requires the "ROLE_" prefix for role-based authorization.
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        // 3. Convert the database User entity into a Spring Security User object, now securely mapped with its specific Role
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(authority) // 💡 FIXED: Passing the user's role securely to the Spring Context
        );
    }
}