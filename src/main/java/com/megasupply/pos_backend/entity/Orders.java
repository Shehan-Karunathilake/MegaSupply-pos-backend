package com.megasupply.pos_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Orders { // 'Order' කියන්නේ SQL වල වෙන් කරපු වචනයක් නිසා අපි 'Orders' කියලා පාවිච්චි කරනවා.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_date")
    private Date orderDate;

    @Column(name = "total_amount")
    private double totalAmount;

    // 💡 පුංචි රහස: එක කස්ටමර් කෙනෙක්ට බිල්පත් ගොඩක් තියෙන්න පුළුවන් (Many to One)
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // 💡 එක බිලක් ඇතුළේ බඩු ගොඩක් තියෙන්න පුළුවන් (One to Many)
    @OneToMany(mappedBy = "orders", cascade = CascadeType.ALL)
    private List<OrderDetails> orderDetails;
}