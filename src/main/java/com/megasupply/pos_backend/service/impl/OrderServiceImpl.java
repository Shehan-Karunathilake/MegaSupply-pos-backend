package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.OrderDetailsDTO;
import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.repo.CustomerRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.repo.OrderDetailsRepo;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    // මේ මොළයට ගබඩාකරුවන් 4 දෙනෙක්ගේම උදව් ඕනේ!
    private final OrdersRepo ordersRepo;
    private final OrderDetailsRepo orderDetailsRepo;
    private final MobilePhoneRepo mobilePhoneRepo; // ෆෝන් තොග අඩු කරන්න
    private final CustomerRepo customerRepo;       // කස්ටමර්ව හොයන්න

    public OrderServiceImpl(OrdersRepo ordersRepo, OrderDetailsRepo orderDetailsRepo, MobilePhoneRepo mobilePhoneRepo, CustomerRepo customerRepo) {
        this.ordersRepo = ordersRepo;
        this.orderDetailsRepo = orderDetailsRepo;
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.customerRepo = customerRepo;
    }

    /**
     * 🎩 මැජික් එක: @Transactional
     * බිල ගහන අතරමගදී කරන්ට් එක ගියොත් හරි මොකක් හරි Error එකක් ආවොත් හරි,
     * බාගෙට සේව් වෙච්ච දේවල් ඔක්කොම ආපහු මකලා (Rollback), සිස්ටම් එක ආරක්‍ෂා කරන්නේ මෙයා!
     */
    @Override
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 1. කස්ටමර්ව Database එකෙන් හොයාගන්නවා
        Customer customer = customerRepo.findById(ordersDTO.getCustomer().getCustomerId())
                .orElseThrow(() -> new RuntimeException("අයියෝ! කස්ටමර්ව හොයාගන්න නෑනේ!"));

        // 2. අලුත් හිස් බිල් කොළයක් (Orders Entity) හදනවා
        Orders order = new Orders();
        order.setOrderDate(new Date()); // අද දවස දානවා
        order.setCustomer(customer);    // කස්ටමර්ගේ නම දානවා
        // (Total ගාණ තාම දන්නේ නෑ, ඒක පස්සේ එකතු කරමු)

        // 3. බිලේ එකතුව (Total) ගණන් කරන්න බිංදුවෙන් පටන් ගන්නවා
        double totalAmount = 0.0;

        // 4. හිස් බිල් කොළය Database එකේ සේව් කරලා, ඒකට අලුත් අංකයක් (ID) ගන්නවා
        Orders savedOrder = ordersRepo.save(order);

        // 5. දැන් කස්ටමර් දීපු පෙට්ටියේ (DTO) තියෙන පොඩි පෙට්ටි (බඩු ලිස්ට් එක) එකින් එක අරන් බලනවා
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            // a. මේ ඉල්ලන ෆෝන් එක ගබඩාවේ තියෙනවද බලමු
            MobilePhone phone = mobilePhoneRepo.findById(itemDTO.getMobilePhone().getPhoneId())
                    .orElseThrow(() -> new RuntimeException("මේ ෆෝන් එක අපේ ගබඩාවේ නෑ!"));

            // b. ඉල්ලන ගාණට වඩා ගබඩාවේ ෆෝන් තියෙනවද කියලා බලමු (Stock Check)
            if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                throw new RuntimeException("බඩු ඉවරයි! " + phone.getModel() + " ෆෝන් අපේ ගබඩාවේ ඇත්තේ " + phone.getStockQuantity() + " යි.");
            }

            // c. කස්ටමර් ඉල්ලපු ගාණ ගබඩාවෙන් අඩු කරමු (Deduct Stock)
            phone.setStockQuantity(phone.getStockQuantity() - itemDTO.getOrderQty());
            mobilePhoneRepo.save(phone); // අඩු කරපු එක සේව් කරනවා

            // d. බිලේ විස්තරේ (OrderDetails Entity) අච්චුව හදනවා
            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder); // මේ විස්තරේ අයිති අර කලින් සේව් කරපු බිලට
            orderDetails.setMobilePhone(phone); // විකුණන ෆෝන් එක
            orderDetails.setOrderQty(itemDTO.getOrderQty()); // කීයක් ගත්තද
            orderDetails.setUnitPrice(phone.getSellingPrice()); // එකක ගාණ

            // e. බිලේ විස්තරේ සේව් කරනවා
            orderDetailsRepo.save(orderDetails);

            // f. මුළු ගාණට මේ ෆෝන් වල ගාණ එකතු කරනවා (Quantity * Unit Price)
            totalAmount = totalAmount + (itemDTO.getOrderQty() * phone.getSellingPrice());
        }

        // 6. ඔක්කොම බඩු ටික ඉවර වුණාම, හොයාගත්ත මුළු ගාණ (Total Amount) අර ප්‍රධාන බිලට දාලා ආයෙත් Update කරනවා.
        savedOrder.setTotalAmount(totalAmount);
        ordersRepo.save(savedOrder);

        return "නියමයි! බිල සාර්ථකව සේව් වුණා. මුළු ගාණ: රු." + totalAmount;
    }
}