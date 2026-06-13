package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.CategoryDTO;
import java.util.List;

/**
 * Interface defining the business logic operations for Categories.
 * Think of this as the "Job Description" for the Category Manager.
 */
public interface CategoryService {

    String saveCategory(CategoryDTO categoryDTO);

    List<CategoryDTO> getAllCategories();

    String deleteCategory(Long categoryId);

    /**
     * Updates an existing category.
     * @param categoryId The ID of the category to update.
     * @param categoryDTO The new data for the category.
     * @return Success message.
     */
    String updateCategory(Long categoryId, CategoryDTO categoryDTO);
}