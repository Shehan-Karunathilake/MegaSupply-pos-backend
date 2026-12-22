package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.CategoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryPriceTest {
    private final AccessoryRepo accessories = mock(AccessoryRepo.class);
    private final MobilePhoneRepo phones = mock(MobilePhoneRepo.class);
    private final CategoryRepo categories = mock(CategoryRepo.class);
    private final ModelMapper mapper = new ModelMapper();
    private final AccessoryServiceImpl accessoryService =
            new AccessoryServiceImpl(accessories, categories, mapper);
    private final MobilePhoneServiceImpl phoneService =
            new MobilePhoneServiceImpl(phones, categories, mapper);

    @Test
    void validatesBothPricesAndAllowsBelowCostSales() {
        for (double value : new double[]{0, -1, 0.001, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(BadRequestException.class, () -> InventoryPriceValidator.validate(value, 10));
            assertThrows(BadRequestException.class, () -> InventoryPriceValidator.validate(10, value));
        }
        assertDoesNotThrow(() -> InventoryPriceValidator.validate(0.01, 0.01));
        assertDoesNotThrow(() -> InventoryPriceValidator.validate(11.25, 10));
    }

    @Test
    void rejectsMissingCostBeforeInsertingOrUpdatingEitherProduct() {
        MobilePhoneDTO phone = new MobilePhoneDTO();
        AccessoryDTO accessory = new AccessoryDTO();
        phone.setSellingPrice(99);
        accessory.setSellingPrice(10);
        assertThrows(BadRequestException.class, () -> phoneService.saveMobilePhone(phone));
        assertThrows(BadRequestException.class, () -> phoneService.updateMobilePhone(1L, phone));
        assertThrows(BadRequestException.class, () -> accessoryService.saveAccessory(accessory));
        assertThrows(BadRequestException.class, () -> accessoryService.updateAccessory(8L, accessory));
        verifyNoInteractions(categories, phones, accessories);
    }

    @Test
    void rejectsInvalidSellingPriceBeforeAnyDatabaseAccess() {
        MobilePhoneDTO phone = new MobilePhoneDTO();
        AccessoryDTO accessory = new AccessoryDTO();
        phone.setBuyingPrice(20);
        accessory.setBuyingPrice(20);
        phone.setSellingPrice(-1);
        accessory.setSellingPrice(0);
        assertThrows(BadRequestException.class, () -> phoneService.saveMobilePhone(phone));
        assertThrows(BadRequestException.class, () -> phoneService.updateMobilePhone(1L, phone));
        assertThrows(BadRequestException.class, () -> accessoryService.saveAccessory(accessory));
        assertThrows(BadRequestException.class, () -> accessoryService.updateAccessory(8L, accessory));
        verifyNoInteractions(categories, phones, accessories);
    }

    @Test
    void reportsCsvLineAndRejectsMissingZeroOrInvalidPrices() {
        String header = "Brand,ItemName,CategoryID,SellingPrice,Stock,BuyingPrice\n";
        for (String tail : new String[]{"20,4,", "20,4", "20,4,0", "20,4,-1", "20,4,NaN",
                "20,4,Infinity", "0,4,1", "NaN,4,1", "20,4,3,000"}) {
            String input = header + "Test,Cable,1," + tail + "\n";
            MockMultipartFile file = new MockMultipartFile("file", "inventory.csv", "text/csv",
                    input.getBytes(StandardCharsets.UTF_8));
            BadRequestException ex = assertThrows(BadRequestException.class,
                    () -> accessoryService.bulkImportAccessories(file));
            assertTrue(ex.getMessage().startsWith("Line 2:"), ex.getMessage());
        }
        verifyNoInteractions(categories, accessories);
    }
}
