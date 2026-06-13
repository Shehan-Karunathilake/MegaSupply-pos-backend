package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.CategoryDTO;
import com.megasupply.pos_backend.service.CategoryService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing inventory categories.
 * Acts as the primary API endpoint for category-related operations.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("/api/v1/categories") // 💡 Changed to plural and added leading slash to perfectly match Angular
@CrossOrigin // 💡 Allows cross-origin requests specifically for this controller
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Constructor injection for CategoryService dependency.
     * * @param categoryService The service layer handling category business logic.
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Retrieves all categories from the database.
     * Mapped directly to GET /api/v1/categories without any additional path variables.
     * * @return ResponseEntity containing a StandardResponse with the list of CategoryDTOs.
     */
    @GetMapping
    public ResponseEntity<StandardResponse> getAllCategories() {

        List<CategoryDTO> categoryDTOList = categoryService.getAllCategories();

        return new ResponseEntity<>(
                new StandardResponse(200, "Categories fetched successfully", categoryDTOList),
                HttpStatus.OK
        );
    }

    /**
     * Saves a new category to the database.
     * Mapped to POST /api/v1/categories/save
     * * @param categoryDTO The category data transfer object containing new category details.
     * @return ResponseEntity containing a StandardResponse with the success message.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveCategory(@RequestBody CategoryDTO categoryDTO) {

        String message = categoryService.saveCategory(categoryDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Category created successfully", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to delete an existing category.
     * Mapped to DELETE /api/v1/categories/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteCategory(@PathVariable Long id) {

        String message = categoryService.deleteCategory(id);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to update an existing category.
     * Mapped to PUT /api/v1/categories/update/{id}
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDTO categoryDTO) {

        String message = categoryService.updateCategory(id, categoryDTO);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

}