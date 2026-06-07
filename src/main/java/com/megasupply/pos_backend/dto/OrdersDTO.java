package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List; // 💡 List කියන එක Import කරන්න මතක තියාගන්න

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDTO {

    private Long orderId;

    private Date orderDate;

    private double totalAmount; // මුළු බිල කීයද?

    // කාටද විකුණුවේ? (අපි කලින් හදපු CustomerDTO එක)
    private CustomerDTO customer;

    // 💡 මෙන්න රහස: ලොකු පෙට්ටිය ඇතුළේ තියෙන පොඩි පෙට්ටි (බඩු) ලැයිස්තුව!
    private List<OrderDetailsDTO> orderDetails;
}