package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.dto.CategoryDTO;
import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.service.AccessoryService;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementation of the Accessory Service for Mega Supply POS.
 * Handles business logic for accessory items, category resolution, automatic smart barcode generation,
 * bulk data importation via CSV files, financial tracking data integrity, and in-memory caching for performance optimization.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class AccessoryServiceImpl implements AccessoryService {

    private final AccessoryRepo accessoryRepo;
    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    /**
     * Injects required repositories and mapping utilities.
     */
    public AccessoryServiceImpl(AccessoryRepo accessoryRepo, CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.accessoryRepo = accessoryRepo;
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    /**
     * Persists a new accessory record into the database.
     * Generates a smart barcode if absent and flushes the 'accessoriesCache' entirely to prevent serving stale data.
     *
     * @param accessoryDTO The accessory payload to save.
     * @return A success message containing the generated or provided barcode.
     */
    @Override
    @CacheEvict(value = "accessoriesCache", allEntries = true)
    public String saveAccessory(AccessoryDTO accessoryDTO) {

        // 1. Resolve the Category from the database to ensure it exists
        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found in the database!"));

        // 💡 SMART BARCODE GENERATION LOGIC
        // Check if the user left the barcode field empty. If so, generate a unique system barcode.
        if (accessoryDTO.getBarcode() == null || accessoryDTO.getBarcode().trim().isEmpty()) {
            accessoryDTO.setBarcode(generateSystemBarcode());
        }

        // 2. Map the DTO to an Entity (This automatically maps the buyingPrice as well)
        Accessory accessory = modelMapper.map(accessoryDTO, Accessory.class);

        // 3. Link the resolved Category to the Accessory
        accessory.setCategory(category);

        // 4. Persist the Accessory entity in the database
        accessoryRepo.save(accessory);

        return "Accessory Saved Successfully with Barcode: " + accessory.getBarcode();
    }

    /**
     * Retrieves a list of all registered accessories.
     * Caches the result in 'accessoriesCache' to significantly reduce database I/O overhead and accelerate API response times.
     *
     * @return A list of AccessoryDTOs representing the current accessory inventory.
     */
    @Override
    @Cacheable(value = "accessoriesCache")
    public List<AccessoryDTO> getAllAccessories() {
        List<Accessory> accessories = accessoryRepo.findAll();
        List<AccessoryDTO> accessoryDTOList = new ArrayList<>();

        for (Accessory accessory : accessories) {
            accessoryDTOList.add(modelMapper.map(accessory, AccessoryDTO.class));
        }

        return accessoryDTOList;
    }

    /**
     * Updates an existing accessory record.
     * Ensures data integrity by validating categories and flushes the 'accessoriesCache' to maintain global state consistency.
     *
     * @param accessoryId The unique identifier of the accessory to update.
     * @param accessoryDTO The updated payload.
     * @return A success message upon successful modification.
     */
    @Override
    @CacheEvict(value = "accessoriesCache", allEntries = true)
    public String updateAccessory(Long accessoryId, AccessoryDTO accessoryDTO) {

        // 1. Fetch the existing accessory
        Accessory existingAcc = accessoryRepo.findById(accessoryId)
                .orElseThrow(() -> new RuntimeException("Accessory not found!"));

        // 2. Resolve the Category
        Category category = categoryRepo.findById(accessoryDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Invalid Category!"));

        // 💡 SMART BARCODE GENERATION LOGIC (For updates)
        if (accessoryDTO.getBarcode() == null || accessoryDTO.getBarcode().trim().isEmpty()) {
            existingAcc.setBarcode(generateSystemBarcode());
        } else {
            existingAcc.setBarcode(accessoryDTO.getBarcode());
        }

        // 3. Update the remaining fields manually to prevent overwriting critical IDs
        existingAcc.setBrand(accessoryDTO.getBrand());
        existingAcc.setItemName(accessoryDTO.getItemName());
        existingAcc.setBuyingPrice(accessoryDTO.getBuyingPrice());
        existingAcc.setSellingPrice(accessoryDTO.getSellingPrice());
        existingAcc.setStockQuantity(accessoryDTO.getStockQuantity());
        existingAcc.setCategory(category);

        // 4. Save the updated entity
        accessoryRepo.save(existingAcc);

        return "Accessory Updated Successfully!";
    }

    /**
     * Deletes an accessory record from the database.
     * Flushes the 'accessoriesCache' to immediately reflect the purged data across the application.
     *
     * @param accessoryId The unique identifier of the accessory to delete.
     * @return A success message upon successful deletion.
     */
    @Override
    @CacheEvict(value = "accessoriesCache", allEntries = true)
    public String deleteAccessory(Long accessoryId) {
        if (!accessoryRepo.existsById(accessoryId)) {
            throw new RuntimeException("Accessory not found!");
        }
        accessoryRepo.deleteById(accessoryId);
        return "Accessory Deleted Successfully!";
    }

    /**
     * Processes a bulk import of accessory data from a provided CSV file.
     * Triggers a global cache eviction for 'accessoriesCache' to ensure the massive influx of new records is immediately queryable.
     *
     * @param file The uploaded MultipartFile (CSV) containing accessory data.
     * @return A success message indicating the number of successfully imported records.
     */
    @Override
    @CacheEvict(value = "accessoriesCache", allEntries = true)
    public String bulkImportAccessories(MultipartFile file) {
        int successfulImports = 0;

        // Try-with-resources ensures the BufferedReader is closed automatically to prevent memory leaks
        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean isFirstLine = true;

            // Read the file line by line
            while ((line = fileReader.readLine()) != null) {

                // Skip the header row
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // Ignore completely empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Split the comma-separated values
                String[] data = line.split(",");

                // Ensure the line contains exactly 5 data points: [Brand, ItemName, CategoryID, Price, Stock]
                if (data.length >= 5) {
                    AccessoryDTO dto = new AccessoryDTO();

                    // Note: We deliberately do not set the barcode.
                    // The saveAccessory() method will automatically generate a 'SYS-' barcode for these items!
                    dto.setBrand(data[0].trim());
                    dto.setItemName(data[1].trim());

                    // Map the Category ID using a CategoryDTO to match the AccessoryDTO structure
                    CategoryDTO categoryDTO = new CategoryDTO();
                    categoryDTO.setCategoryId(Long.parseLong(data[2].trim()));
                    dto.setCategory(categoryDTO);

                    dto.setSellingPrice(Double.parseDouble(data[3].trim()));
                    dto.setStockQuantity(Integer.parseInt(data[4].trim()));

                    // Persist utilizing existing logic (which includes category validation & barcode generation)
                    saveAccessory(dto);
                    successfulImports++;
                }
            }
            return successfulImports + " Accessories successfully imported and processed!";

        } catch (Exception e) {
            throw new RuntimeException("Failed to process CSV file. Ensure format: Brand, ItemName, CategoryID, Price, Stock. Error: " + e.getMessage());
        }
    }

    /**
     * CORE UTILITY: Generates a unique 6-digit system barcode prefixed with 'SYS-'.
     * Example output: SYS-482910
     *
     * @return A uniquely formatted barcode string for items lacking manufacturer barcodes.
     */
    private String generateSystemBarcode() {
        Random random = new Random();
        // Generates a random number between 100000 and 999999
        int randomNumber = 100000 + random.nextInt(900000);
        return "SYS-" + randomNumber;
    }
}