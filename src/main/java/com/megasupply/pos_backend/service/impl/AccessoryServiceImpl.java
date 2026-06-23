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
import java.util.Random;

/**
 * Implementation of the Accessory Service for Mega Supply POS.
 * Handles business logic for accessory items, category resolution, and automatic smart barcode generation.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class AccessoryServiceImpl implements AccessoryService {

    private final AccessoryRepo accessoryRepo;
    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    /**
     * Injects required repositories and utilities.
     */
    public AccessoryServiceImpl(AccessoryRepo accessoryRepo, CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.accessoryRepo = accessoryRepo;
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveAccessory(AccessoryDTO accessoryDTO) {

        // 1. Resolve the Category from the database to ensure it exists
        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found in the database!"));

        // 💡 SMART BARCODE GENERATION LOGIC
        // Check if the user left the barcode field empty. If so, generate a unique system barcode.
        if (accessoryDTO.getBarcode() == null || accessoryDTO.getBarcode().trim().isEmpty()) {
            accessoryDTO.setBarcode(generateSystemBarcode());
        }

        // 2. Map the DTO to an Entity
        Accessory accessory = modelMapper.map(accessoryDTO, Accessory.class);

        // 3. Link the resolved Category to the Accessory
        accessory.setCategory(category);

        // 4. Persist the Accessory entity in the database
        accessoryRepo.save(accessory);

        return "Accessory Saved Successfully with Barcode: " + accessory.getBarcode();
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

        // 1. Fetch the existing accessory
        Accessory existingAcc = accessoryRepo.findById(accessoryId)
                .orElseThrow(() -> new RuntimeException("Accessory not found!"));

        // 2. Resolve the Category
        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Invalid Category!"));

        // 💡 SMART BARCODE GENERATION LOGIC (For updates)
        // If the user accidentally clears the barcode during an update, generate a new one.
        if (accessoryDTO.getBarcode() == null || accessoryDTO.getBarcode().trim().isEmpty()) {
            existingAcc.setBarcode(generateSystemBarcode());
        } else {
            existingAcc.setBarcode(accessoryDTO.getBarcode());
        }

        // 3. Update the remaining fields manually
        existingAcc.setBrand(accessoryDTO.getBrand());
        existingAcc.setItemName(accessoryDTO.getItemName());
        existingAcc.setSellingPrice(accessoryDTO.getSellingPrice());
        existingAcc.setStockQuantity(accessoryDTO.getStockQuantity());
        existingAcc.setCategory(category);

        // 4. Save the updated entity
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

    /**
     * 💡 CORE UTILITY: Generates a unique 6-digit system barcode prefixed with 'SYS-'.
     * Example output: SYS-482910
     * * @return A uniquely formatted barcode string for items lacking manufacturer barcodes.
     */
    private String generateSystemBarcode() {
        Random random = new Random();
        // Generates a random number between 100000 and 999999
        int randomNumber = 100000 + random.nextInt(900000);
        return "SYS-" + randomNumber;
    }
}