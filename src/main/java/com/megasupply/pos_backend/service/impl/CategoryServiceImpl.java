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
 * Implementation of the CategoryService.
 * This is the actual "Manager" who does the hard work!
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    // කළමනාකරුට වැඩ කරන්න ඕනේ කරන සේවකයින් දෙන්නා: ගබඩාකරු සහ පැකින් මැෂිම
    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    public CategoryServiceImpl(CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveCategory(CategoryDTO categoryDTO) {
        // 1. පිටින් ආපු DTO පෙට්ටිය, පැකින් මැෂිමට දාලා Entity අච්චුවක් බවට පත් කරනවා.
        Category category = modelMapper.map(categoryDTO, Category.class);

        // 2. ඒ අච්චුව ගබඩාකරුට දීලා Database එකේ සේව් කරනවා.
        categoryRepo.save(category);

        return "Category Saved Successfully!";
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        // 1. ගබඩාකරු ලවා ගබඩාවේ තියෙන ඔක්කොම අච්චු ටික (Entities) ගේනවා.
        List<Category> categories = categoryRepo.findAll();

        // 2. යවන්න ඕනේ කරන DTO පෙට්ටි දාන්න හිස් ලැයිස්තුවක් හදනවා.
        List<CategoryDTO> categoryDTOList = new ArrayList<>();

        // 3. එකින් එක අච්චුව අරන් පැකින් මැෂිමට දාලා පෙට්ටි වලට දානවා (Loop).
        for (Category category : categories) {
            CategoryDTO dto = modelMapper.map(category, CategoryDTO.class);
            categoryDTOList.add(dto);
        }

        // 4. අන්තිමට පෙට්ටි ලැයිස්තුව එළියට දෙනවා.
        return categoryDTOList;
    }
}