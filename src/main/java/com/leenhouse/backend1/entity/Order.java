package com.leenhouse.backend1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

// package com.leenhouse.backend1.entity;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private double totalPrice;
    private String address;
    private String phoneNumber;

    private String note;
    private String paymentMethod;
    private double shippingFee;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;
    // Thêm vào trong class Order
public void addItems(List<OrderItem> orderItems) {
    this.items = orderItems;
    if (orderItems != null) {
        for (OrderItem item : orderItems) {
            item.setOrder(this); // Rất quan trọng: Gán ngược lại để JPA biết item này thuộc về order nào
        }
    }
}
}
