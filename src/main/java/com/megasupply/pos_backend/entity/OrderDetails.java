package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")
    private Long orderDetailId;

    // 💡 මේක අයිති වෙන්නේ කොයි බිලටද? (Many details to One order)
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Orders orders;

    // 💡 මේ විකුණුවේ මොන ෆෝන් එකද?
    @ManyToOne
    @JoinColumn(name = "phone_id", nullable = false)
    private MobilePhone mobilePhone;

    @Column(name = "order_qty")
    private int orderQty; // කීයක් ගත්තද?

    @Column(name = "unit_price")
    private double unitPrice; // එකක ගාණ කීයද?
}