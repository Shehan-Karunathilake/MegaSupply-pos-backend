package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.CategoryDTO;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.service.CategoryService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the CategoryService interface.
 * Handles the business logic for all category-related operations.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    /**
     * Constructor injection for required dependencies.
     * * @param categoryRepo Repository for database operations on Categories.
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
        // Map the incoming DTO to a Category Entity
        Category category = modelMapper.map(categoryDTO, Category.class);

        // Persist the entity to the database
        categoryRepo.save(category);

        return "Category Saved Successfully!";
    }

    /**
     * Retrieves all categories from the database.
     * Maps the retrieved Entities back to DTOs for safe transfer.
     *
     * @return A list of CategoryDTOs representing all categories.
     */
    @Override
    public List<CategoryDTO> getAllCategories() {
        // Fetch all category entities from the database
        List<Category> categories = categoryRepo.findAll();

        // Initialize a list to hold the mapped DTOs
        List<CategoryDTO> categoryDTOList = new ArrayList<>();

        // Iterate through the entities and map each to a DTO
        for (Category category : categories) {
            CategoryDTO dto = modelMapper.map(category, CategoryDTO.class);
            categoryDTOList.add(dto);
        }

        // Return the populated list of DTOs
        return categoryDTOList;
    }

    /**
     * Deletes a category from the database using its ID.
     * @param categoryId The ID of the category to delete.
     * @return Success message.
     */
    @Override
    public String deleteCategory(Long categoryId) {
        // Database එකේ මේ ID එකට අදාළ Category එකක් තියෙනවද බලනවා
        if (categoryRepo.existsById(categoryId)) {
            categoryRepo.deleteById(categoryId);
            return "Category Deleted Successfully!";
        } else {
            throw new RuntimeException("Category not found with ID: " + categoryId);
        }
    }

    @Override
    public String updateCategory(Long categoryId, CategoryDTO categoryDTO) {
        // 1. පරණ Category එක Database එකේ තියෙනවද බලනවා
        if (categoryRepo.existsById(categoryId)) {

            // 2. තියෙනවා නම් ඒක එළියට ගන්නවා
            Category existingCategory = categoryRepo.findById(categoryId).get();

            // 3. අලුත් DTO එකේ තියෙන දත්ත ටික පරණ එකට දානවා (Update කරනවා)
            existingCategory.setCategoryName(categoryDTO.getCategoryName());
            existingCategory.setDescription(categoryDTO.getDescription());

            // 4. ආයෙත් Database එකේ සේව් කරනවා
            categoryRepo.save(existingCategory);

            return "Category Updated Successfully!";
        } else {
            throw new RuntimeException("Category not found with ID: " + categoryId);
        }
    }

}