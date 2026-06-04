package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for User entity.
 */
@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    /**
     * Custom method to find a user by their exact username.
     * Used mainly for authentication and login.
     * * @param username The login username provided by the employee
     * @return Optional<User> containing the user if found, or empty if not.
     */
    Optional<User> findByUsername(String username);
}