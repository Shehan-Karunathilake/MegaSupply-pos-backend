package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Automated Background Service for Mega Supply Supply Chain Management.
 * Monitors inventory levels utilizing Cron Jobs and automatically dispatches
 * Purchase Orders (Emails) to suppliers when stock falls below operational thresholds.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
@RequiredArgsConstructor
@Slf4j // Allows professional backend logging
public class InventoryAutomationService {

    private final MobilePhoneRepo phoneRepository;
    private final AccessoryRepo accessoryRepository;
    private final JavaMailSender mailSender;

    // Minimum stock level before triggering an alert (Can be moved to application.properties)
    private final int LOW_STOCK_THRESHOLD = 5;

    // Default supplier email (In a real enterprise app, each product might have a specific supplier email)
    private final String SUPPLIER_EMAIL = "supplier.electronics@example.com";

    /**
     * Executes automatically every night at 11:30 PM (23:30).
     * Cron format: "Second Minute Hour Day Month Weekday"
     */
    @Scheduled(cron = "0 30 23 * * ?")
    public void executeDailyInventoryCheck() {
        log.info("🔍 Mega Supply Auto-System: Starting daily inventory check...");

        List<MobilePhone> lowStockPhones = phoneRepository.findByStockQuantityLessThanEqual(LOW_STOCK_THRESHOLD);
        List<Accessory> lowStockAccessories = accessoryRepository.findByStockQuantityLessThanEqual(LOW_STOCK_THRESHOLD);

        if (!lowStockPhones.isEmpty() || !lowStockAccessories.isEmpty()) {
            log.warn("⚠️ Low stock detected! Generating Purchase Order for supplier...");
            sendPurchaseOrderEmail(lowStockPhones, lowStockAccessories);
        } else {
            log.info("✅ Inventory levels are optimal. No purchase orders needed today.");
        }
    }

    /**
     * Constructs and transmits the automated Purchase Order email to the supplier.
     */
    private void sendPurchaseOrderEmail(List<MobilePhone> phones, List<Accessory> accessories) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(SUPPLIER_EMAIL);
            message.setSubject("URGENT: Purchase Order from Mega Supply - " + LocalDate.now());

            StringBuilder emailBody = new StringBuilder();
            emailBody.append("Dear Supplier,\n\n");
            emailBody.append("Please consider this as an official Purchase Order from Mega Supply. ");
            emailBody.append("The following items have reached critically low stock levels and require immediate replenishment:\n\n");

            if (!phones.isEmpty()) {
                emailBody.append("📱 MOBILE PHONES:\n");
                for (MobilePhone phone : phones) {
                    emailBody.append("- ").append(phone.getBrand()).append(" ").append(phone.getModel())
                            .append(" (Current Stock: ").append(phone.getStockQuantity()).append(")\n");
                }
                emailBody.append("\n");
            }

            if (!accessories.isEmpty()) {
                emailBody.append("🎧 ACCESSORIES:\n");
                for (Accessory accessory : accessories) {
                    emailBody.append("- ").append(accessory.getBrand()).append(" ").append(accessory.getItemName())
                            .append(" (Current Stock: ").append(accessory.getStockQuantity()).append(")\n");
                }
                emailBody.append("\n");
            }

            emailBody.append("Please dispatch a new batch of these items at your earliest convenience. ");
            emailBody.append("Let us know the estimated delivery date and the total invoice amount.\n\n");
            emailBody.append("Best Regards,\n");
            emailBody.append("Automated Supply Chain System\n");
            emailBody.append("Mega Supply POS\n");

            message.setText(emailBody.toString());

            // Dispatch the email
            mailSender.send(message);

            log.info("📧 Successfully dispatched Purchase Order email to: {}", SUPPLIER_EMAIL);

        } catch (Exception e) {
            log.error("❌ Failed to send automated Purchase Order email. Reason: {}", e.getMessage());
        }
    }
}