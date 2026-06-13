package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Category entity.
 * Handles all database operations (CRUD) for product categories.
 */
@Repository
public interface CategoryRepo extends JpaRepository<Category, Long> {
    // JpaRepository magically provides methods like save(), findAll(), findById(), deleteById()

    List<Category> findByIsActiveTrue();
}