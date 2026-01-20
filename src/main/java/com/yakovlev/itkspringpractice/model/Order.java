package com.yakovlev.itkspringpractice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @NotNull(message = "Покупатель обязателен")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "order_products",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products = new ArrayList<>();

    @NotNull(message = "Дата заказа обязательна")
    @Column(name = "order_date", nullable = false)
    private java.time.LocalDateTime orderDate;

    @NotBlank(message = "Адрес доставки обязателен")
    @Size(min = 5, max = 500, message = "Адрес доставки должен быть от 5 до 500 символов")
    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    @NotNull(message = "Общая стоимость обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Общая стоимость должна быть больше 0")
    @Digits(integer = 10, fraction = 2, message = "Общая стоимость должна иметь не более 10 цифр до запятой и 2 после")
    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @NotBlank(message = "Статус заказа обязателен")
    @Pattern(regexp = "^(PENDING|PROCESSING|SHIPPED|DELIVERED|CANCELLED)$",
            message = "Статус заказа должен быть одним из: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED")
    @Column(name = "order_status", nullable = false)
    private String orderStatus = "PENDING";

    @PrePersist
    protected void onCreate() {
        if (orderDate == null) {
            orderDate = java.time.LocalDateTime.now();
        }
    }

    public void addProduct(Product product) {
        this.products.add(product);
    }

    public void removeProduct(Product product) {
        this.products.remove(product);
    }

    public void calculateTotalPrice() {
        if (products != null && !products.isEmpty()) {
            this.totalPrice = products.stream()
                    .map(Product::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            this.totalPrice = BigDecimal.ZERO;
        }
    }
}