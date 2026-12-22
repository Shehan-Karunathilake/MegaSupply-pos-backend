package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.service.MobilePhoneService;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.exception.BadRequestException;

/**
 * Implementation of the MobilePhoneService.
 * Handles the business logic for managing mobile phone inventory, ensuring data integrity,
 * seamlessly processing financial cost modifications, and integrating in-memory caching for performance optimization.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class MobilePhoneServiceImpl implements MobilePhoneService {

    private final MobilePhoneRepo mobilePhoneRepo;
    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    /**
     * Constructor-based dependency injection.
     */
    public MobilePhoneServiceImpl(MobilePhoneRepo mobilePhoneRepo, CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    /**
     * Saves a new mobile phone record into the database.
     * Validates the existence of the associated category to prevent transient property exceptions.
     * Flushes the 'mobilePhonesCache' entirely to prevent serving stale data to the client.
     *
     * @param mobilePhoneDTO The data transfer object containing mobile phone details (including buying price).
     * @return A success message upon successful persistence.
     */
    @Override
    @CacheEvict(value = "mobilePhonesCache", allEntries = true)
    public String saveMobilePhone(MobilePhoneDTO mobilePhoneDTO) {
        InventoryPriceValidator.validate(mobilePhoneDTO.getBuyingPrice(), mobilePhoneDTO.getSellingPrice());

        // 1. Fetch the managed Category entity from the database to ensure it exists
        Category category = categoryRepo.findById(mobilePhoneDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new BadRequestException("Invalid Category! Please select a valid category from the system."));

        // 2. Map the incoming DTO to the MobilePhone entity
        MobilePhone mobilePhone = modelMapper.map(mobilePhoneDTO, MobilePhone.class);

        // 3. Explicitly set the managed category to ensure referential integrity
        mobilePhone.setCategory(category);

        // 4. Persist the new mobile phone record to the database
        mobilePhoneRepo.save(mobilePhone);

        return "Mobile Phone Saved Successfully!";
    }

    /**
     * Retrieves a list of all registered mobile phones.
     * Caches the result to optimize performance and significantly reduce database I/O overhead.
     *
     * @return A list of MobilePhoneDTOs representing the current inventory.
     */
    @Override
    @Cacheable(value = "mobilePhonesCache")
    public List<MobilePhoneDTO> getAllMobilePhones() {

        List<MobilePhone> phones = mobilePhoneRepo.findAll();
        List<MobilePhoneDTO> phoneDTOList = new ArrayList<>();

        for (MobilePhone phone : phones) {
            phoneDTOList.add(modelMapper.map(phone, MobilePhoneDTO.class));
        }

        return phoneDTOList;
    }

    /**
     * Updates an existing mobile phone record.
     * Ensures both the mobile phone and the updated category exist before applying changes.
     * Flushes the 'mobilePhonesCache' entirely to ensure cache consistency.
     *
     * @param phoneId The unique identifier of the phone to update.
     * @param mobilePhoneDTO The DTO containing the updated values.
     * @return A success message upon successful update.
     */
    @Override
    @CacheEvict(value = "mobilePhonesCache", allEntries = true)
    public String updateMobilePhone(Long phoneId, MobilePhoneDTO mobilePhoneDTO) {
        InventoryPriceValidator.validate(mobilePhoneDTO.getBuyingPrice(), mobilePhoneDTO.getSellingPrice());

        MobilePhone existingPhone = mobilePhoneRepo.findById(phoneId)
                .orElseThrow(() -> new NotFoundException("Mobile Phone not found with ID: " + phoneId));

        Category category = categoryRepo.findById(mobilePhoneDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new BadRequestException("Invalid Category! Please select a valid category."));

        // Update the entity fields with new values from the DTO
        existingPhone.setBrand(mobilePhoneDTO.getBrand());
        existingPhone.setModel(mobilePhoneDTO.getModel());
        existingPhone.setImeiNumber(mobilePhoneDTO.getImeiNumber());
        existingPhone.setBuyingPrice(mobilePhoneDTO.getBuyingPrice());
        existingPhone.setSellingPrice(mobilePhoneDTO.getSellingPrice());
        existingPhone.setStockQuantity(mobilePhoneDTO.getStockQuantity());

        // Re-assign the validated category
        existingPhone.setCategory(category);

        mobilePhoneRepo.save(existingPhone);
        return "Mobile Phone Updated Successfully!";
    }

    /**
     * Deletes a mobile phone record from the database.
     * Flushes the 'mobilePhonesCache' entirely to reflect the deletion immediately.
     *
     * @param phoneId The unique identifier of the phone to delete.
     * @return A success message upon successful deletion.
     */
    @Override
    @CacheEvict(value = "mobilePhonesCache", allEntries = true)
    public String deleteMobilePhone(Long phoneId) {

        if (!mobilePhoneRepo.existsById(phoneId)) {
            throw new NotFoundException("Mobile Phone not found with ID: " + phoneId);
        }

        mobilePhoneRepo.deleteById(phoneId);
        return "Mobile Phone Deleted Successfully!";
    }
}