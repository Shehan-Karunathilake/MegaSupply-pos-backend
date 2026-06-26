package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import com.megasupply.pos_backend.entity.Category;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.service.MobilePhoneService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the MobilePhoneService.
 * Handles the business logic for managing mobile phone inventory, ensuring data integrity,
 * and seamlessly processing financial cost modifications.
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
     *
     * @param mobilePhoneDTO The data transfer object containing mobile phone details (including buying price).
     * @return A success message upon successful persistence.
     */
    @Override
    public String saveMobilePhone(MobilePhoneDTO mobilePhoneDTO) {

        // 1. Fetch the managed Category entity from the database to ensure it exists
        Category category = categoryRepo.findById(mobilePhoneDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Invalid Category! Please select a valid category from the system."));

        // 2. Map the incoming DTO to the MobilePhone entity
        // 💡 Note: ModelMapper automatically maps the newly added 'buyingPrice' field.
        MobilePhone mobilePhone = modelMapper.map(mobilePhoneDTO, MobilePhone.class);

        // 3. Explicitly set the managed category to ensure referential integrity
        mobilePhone.setCategory(category);

        // 4. Persist the new mobile phone record to the database
        mobilePhoneRepo.save(mobilePhone);

        return "Mobile Phone Saved Successfully!";
    }

    /**
     * Retrieves a list of all registered mobile phones.
     *
     * @return A list of MobilePhoneDTOs representing the current inventory.
     */
    @Override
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
     *
     * @param phoneId The unique identifier of the phone to update.
     * @param mobilePhoneDTO The DTO containing the updated values.
     * @return A success message upon successful update.
     */
    @Override
    public String updateMobilePhone(Long phoneId, MobilePhoneDTO mobilePhoneDTO) {

        MobilePhone existingPhone = mobilePhoneRepo.findById(phoneId)
                .orElseThrow(() -> new RuntimeException("Mobile Phone not found with ID: " + phoneId));

        Category category = categoryRepo.findById(mobilePhoneDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("Invalid Category! Please select a valid category."));

        // Update the entity fields with new values from the DTO
        existingPhone.setBrand(mobilePhoneDTO.getBrand());
        existingPhone.setModel(mobilePhoneDTO.getModel());
        existingPhone.setImeiNumber(mobilePhoneDTO.getImeiNumber());

        // 💡 FIXED: Explicitly map the new buying price to ensure cost updates are persisted correctly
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
     *
     * @param phoneId The unique identifier of the phone to delete.
     * @return A success message upon successful deletion.
     */
    @Override
    public String deleteMobilePhone(Long phoneId) {

        if (!mobilePhoneRepo.existsById(phoneId)) {
            throw new RuntimeException("Mobile Phone not found with ID: " + phoneId);
        }

        mobilePhoneRepo.deleteById(phoneId);
        return "Mobile Phone Deleted Successfully!";
    }
}