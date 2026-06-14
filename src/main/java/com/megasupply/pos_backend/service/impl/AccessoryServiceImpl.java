package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.service.AccessoryService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccessoryServiceImpl implements AccessoryService {

    private final AccessoryRepo accessoryRepo;
    private final CategoryRepo categoryRepo; // Category එක තියෙනවද බලන්න
    private final ModelMapper modelMapper;

    public AccessoryServiceImpl(AccessoryRepo accessoryRepo, CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.accessoryRepo = accessoryRepo;
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveAccessory(AccessoryDTO accessoryDTO) {

        // 1. Category එක තියෙනවද කියලා Database එකෙන් හොයනවා
        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("අයියෝ! ඔයා දීපු Category එක අපේ ගබඩාවේ නෑ!"));

        // 2. DTO එක Entity එකක් කරනවා
        Accessory accessory = modelMapper.map(accessoryDTO, Accessory.class);

        // 3. Category එක ලින්ක් කරනවා
        accessory.setCategory(category);

        // 4. සේව් කරනවා!
        accessoryRepo.save(accessory);

        return "Accessory Saved Successfully!";
    }

    @Override
    public List<AccessoryDTO> getAllAccessories() {
        List<Accessory> accessories = accessoryRepo.findAll();
        List<AccessoryDTO> accessoryDTOList = new ArrayList<>();

        for (Accessory accessory : accessories) {
            accessoryDTOList.add(modelMapper.map(accessory, AccessoryDTO.class));
        }

        return accessoryDTOList;
    }

    @Override
    public String updateAccessory(Long accessoryId, AccessoryDTO accessoryDTO) {
        Accessory existingAcc = accessoryRepo.findById(accessoryId)
                .orElseThrow(() -> new RuntimeException("Accessory not found!"));

        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Invalid Category!"));

        existingAcc.setBarcode(accessoryDTO.getBarcode());
        existingAcc.setBrand(accessoryDTO.getBrand());
        existingAcc.setItemName(accessoryDTO.getItemName());
        existingAcc.setSellingPrice(accessoryDTO.getSellingPrice());
        existingAcc.setStockQuantity(accessoryDTO.getStockQuantity());
        existingAcc.setCategory(category); // 💡 Re-assign category

        accessoryRepo.save(existingAcc);
        return "Accessory Updated Successfully!";
    }

    @Override
    public String deleteAccessory(Long accessoryId) {
        if (!accessoryRepo.existsById(accessoryId)) {
            throw new RuntimeException("Accessory not found!");
        }
        accessoryRepo.deleteById(accessoryId);
        return "Accessory Deleted Successfully!";
    }
}