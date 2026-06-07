package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsDTO {

    private Long orderDetailId;

    // මේ විකුණන්නේ මොන ෆෝන් එකද? (අපි කලින් හදපු MobilePhoneDTO එක පාවිච්චි කරනවා)
    private MobilePhoneDTO mobilePhone;

    private int orderQty; // කීයක් ගත්තද?

    private double unitPrice; // එකක ගාණ කීයද?
}