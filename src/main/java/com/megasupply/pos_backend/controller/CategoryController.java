package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.CategoryDTO;
import com.megasupply.pos_backend.service.CategoryService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Category operations.
 * This is the "Front Desk" where Angular sends its requests.
 */
@RestController // 💡 "මෙයා තමයි පිළිගැනීමේ නිලධාරියා" කියලා Spring Boot එකට කියනවා
@RequestMapping("api/v1/category") // 💡 මේ දොරටුවේ නම (ලිපිනය)
@CrossOrigin // 💡 Angular (Port 4200) එකට ඇතුළට එන්න අවසර දෙනවා
public class CategoryController {

    // පිළිගැනීමේ නිලධාරියාට වැඩ කරන්න කළමනාකරුව (Service) අත්‍යවශ්‍යයි
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Endpoint to save a new category.
     * PostMapping is used when we want to CREATE something new.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveCategory(@RequestBody CategoryDTO categoryDTO) {

        // 1. කළමනාකරුට (Service) දත්ත ටික දීලා වැඩේ කරගන්නවා
        String message = categoryService.saveCategory(categoryDTO);

        // 2. ලස්සන බන්දේසියක තියලා උත්තරය Angular එකට යවනවා
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to get all categories.
     * GetMapping is used when we want to READ data.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllCategories() {

        // 1. කළමනාකරුගෙන් ලැයිස්තුව ඉල්ලගන්නවා
        List<CategoryDTO> categoryDTOList = categoryService.getAllCategories();

        // 2. බන්දේසියේ තියලා යවනවා
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", categoryDTOList),
                HttpStatus.OK
        );
    }
}