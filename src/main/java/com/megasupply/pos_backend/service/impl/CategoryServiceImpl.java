package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.CategoryDTO;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.service.CategoryService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import com.megasupply.pos_backend.exception.NotFoundException;

/**
 * Implementation of the CategoryService interface.
 * Handles the business logic for all category-related operations including Soft Deletion.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    /**
     * Constructor injection for required dependencies.
     *
     * @param categoryRepo Repository for database operations on Categories.
     * @param modelMapper Utility for object mapping between Entities and DTOs.
     */
    public CategoryServiceImpl(CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    /**
     * Saves a new category to the database.
     * Maps the incoming DTO to an Entity before persisting.
     *
     * @param categoryDTO The data transfer object containing category details.
     * @return A success message upon successful saving.
     */
    @Override
    public String saveCategory(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO, Category.class);
        categoryRepo.save(category);
        return "Category Saved Successfully!";
    }

    /**
     * Retrieves all ACTIVE categories from the database.
     * Ignores categories that have been soft-deleted (isActive = false).
     *
     * @return A list of CategoryDTOs representing active categories.
     */
    @Override
    public List<CategoryDTO> getAllCategories() {
        // Fetch ONLY active category entities from the database
        List<Category> categories = categoryRepo.findByIsActiveTrue();

        List<CategoryDTO> categoryDTOList = new ArrayList<>();

        for (Category category : categories) {
            CategoryDTO dto = modelMapper.map(category, CategoryDTO.class);
            categoryDTOList.add(dto);
        }

        return categoryDTOList;
    }

    /**
     * Performs a SOFT DELETE on a category.
     * Instead of permanently removing the record and causing Foreign Key constraint errors,
     * this updates the isActive status to false.
     *
     * @param categoryId The ID of the category to be soft-deleted.
     * @return Success message.
     */
    @Override
    public String deleteCategory(Long categoryId) {
        if (categoryRepo.existsById(categoryId)) {
            Category existingCategory = categoryRepo.findById(categoryId).get();

            // 💡 Perform Soft Delete by setting isActive to false
            existingCategory.setActive(false);

            categoryRepo.save(existingCategory);
            return "Category Soft Deleted Successfully!";
        } else {
            throw new NotFoundException("Category not found with ID: " + categoryId);
        }
    }

    /**
     * Updates the details of an existing category.
     *
     * @param categoryId The ID of the category to update.
     * @param categoryDTO The new data payload for the category.
     * @return Success message.
     */
    @Override
    public String updateCategory(Long categoryId, CategoryDTO categoryDTO) {
        if (categoryRepo.existsById(categoryId)) {
            Category existingCategory = categoryRepo.findById(categoryId).get();

            // Update the entity with new values from the DTO
            existingCategory.setCategoryName(categoryDTO.getCategoryName());
            existingCategory.setDescription(categoryDTO.getDescription());

            categoryRepo.save(existingCategory);
            return "Category Updated Successfully!";
        } else {
            throw new NotFoundException("Category not found with ID: " + categoryId);
        }
    }
}