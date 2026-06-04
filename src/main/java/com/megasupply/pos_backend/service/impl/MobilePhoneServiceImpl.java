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
 * Handles the logic of saving phones and ensuring they belong to a valid Category.
 */
@Service
public class MobilePhoneServiceImpl implements MobilePhoneService {

    private final MobilePhoneRepo mobilePhoneRepo;
    private final CategoryRepo categoryRepo; // 💡 කාරණාව: කාණ්ඩය ඇත්තටම තියෙනවද බලන්න මෙයා ඕනේ!
    private final ModelMapper modelMapper;

    public MobilePhoneServiceImpl(MobilePhoneRepo mobilePhoneRepo, CategoryRepo categoryRepo, ModelMapper modelMapper) {
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.categoryRepo = categoryRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveMobilePhone(MobilePhoneDTO mobilePhoneDTO) {

        // 1. කස්ටමර් එවපු Category ID එක අරගෙන, ඒක ඇත්තටම Database එකේ තියෙනවද කියලා බලනවා.
        // නැත්නම්, "Category not found!" කියලා එරර් එකක් විසි කරනවා (Throw).
        Category category = categoryRepo.findById(mobilePhoneDTO.getCategory().getCategoryId())
                .orElseThrow(() -> new RuntimeException("අයියෝ! ඔයා දීපු Category එක අපේ ගබඩාවේ නෑනේ!"));

        // 2. DTO පෙට්ටියෙන් Entity අච්චුව හදාගන්නවා
        MobilePhone mobilePhone = modelMapper.map(mobilePhoneDTO, MobilePhone.class);

        // 3. අර අපි හොයාගත්ත නියම Category එක මේ ෆෝන් එකට සම්බන්ධ කරනවා (ආරක්ෂාව සඳහා)
        mobilePhone.setCategory(category);

        // 4. ගබඩාවේ සේව් කරනවා!
        mobilePhoneRepo.save(mobilePhone);

        return "Mobile Phone Saved Successfully!";
    }

    @Override
    public List<MobilePhoneDTO> getAllMobilePhones() {

        List<MobilePhone> phones = mobilePhoneRepo.findAll();
        List<MobilePhoneDTO> phoneDTOList = new ArrayList<>();

        for (MobilePhone phone : phones) {
            phoneDTOList.add(modelMapper.map(phone, MobilePhoneDTO.class));
        }

        return phoneDTOList;
    }
}