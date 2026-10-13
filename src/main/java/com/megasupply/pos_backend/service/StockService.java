package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import com.megasupply.pos_backend.util.SecurityUtils;

/**
 * Lets ANY logged-in user (cashiers included) record that new stock has arrived.
 * It can only ADD units. Changing prices, costs or reducing stock still needs an administrator.
 * Every change is recorded by the audit (Envers) history of the item.
 */
@Service
@Slf4j
public class StockService {

    /** Largest number of units that can be received in one step. Guards against typing mistakes. */
    private static final int MAX_UNITS_PER_RECEIPT = 10000;

    private final MobilePhoneRepo mobilePhoneRepo;
    private final AccessoryRepo accessoryRepo;

    public StockService(MobilePhoneRepo mobilePhoneRepo, AccessoryRepo accessoryRepo) {
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.accessoryRepo = accessoryRepo;
    }

    /**
     * Adds units to a mobile phone's stock.
     *
     * @param phoneId  The phone that received new units.
     * @param quantity How many units arrived (1 to 10,000).
     * @return A confirmation message that includes the new stock level.
     */
    @CacheEvict(value = "mobilePhonesCache", allEntries = true) // stock changed -> clear the cached phone list
    @Transactional
    public String receivePhoneStock(Long phoneId, int quantity) {
        validateQuantity(quantity);

        // Row-locked read, so two people adding stock at the same moment cannot overwrite each other
        MobilePhone phone = mobilePhoneRepo.findByIdForUpdate(phoneId)
                .orElseThrow(() -> new NotFoundException("Mobile Phone not found with ID: " + phoneId));

        phone.setStockQuantity(phone.getStockQuantity() + quantity);
        mobilePhoneRepo.save(phone);

        log.info("Stock received by '{}': phone #{} +{} units (now {})",
                SecurityUtils.currentUsername(), phoneId, quantity, phone.getStockQuantity());

        return "Stock updated. " + phone.getBrand() + " " + phone.getModel()
                + " now has " + phone.getStockQuantity() + " units.";
    }

    /**
     * Adds units to an accessory's stock.
     *
     * @param accessoryId The accessory that received new units.
     * @param quantity    How many units arrived (1 to 10,000).
     * @return A confirmation message that includes the new stock level.
     */
    @CacheEvict(value = "accessoriesCache", allEntries = true) // stock changed -> clear the cached accessory list
    @Transactional
    public String receiveAccessoryStock(Long accessoryId, int quantity) {
        validateQuantity(quantity);

        Accessory accessory = accessoryRepo.findByIdForUpdate(accessoryId)
                .orElseThrow(() -> new NotFoundException("Accessory not found with ID: " + accessoryId));

        accessory.setStockQuantity(accessory.getStockQuantity() + quantity);
        accessoryRepo.save(accessory);

        log.info("Stock received by '{}': accessory #{} +{} units (now {})",
                SecurityUtils.currentUsername(), accessoryId, quantity, accessory.getStockQuantity());

        return "Stock updated. " + accessory.getItemName()
                + " now has " + accessory.getStockQuantity() + " units.";
    }

    /** Rejects zero, negative and unrealistically large quantities. */
    private void validateQuantity(int quantity) {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1.");
        }
        if (quantity > MAX_UNITS_PER_RECEIPT) {
            throw new BadRequestException("Quantity cannot be more than " + MAX_UNITS_PER_RECEIPT + " in one step.");
        }
    }
}
