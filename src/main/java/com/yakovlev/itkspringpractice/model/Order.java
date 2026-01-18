package com.yakovlev.itkspringpractice.model;

import com.fasterxml.jackson.annotation.JsonView;
import com.yakovlev.itkspringpractice.jsonView.Views;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by alexi on 17.01.2026
 */

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView(Views.Public.class)
    private Long id;

    @ManyToOne(cascade = CascadeType.REFRESH, fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @JsonView(Views.OrderDetails.class)
    private User user;

    @Column(name = "user's_products")
    @JsonView(Views.OrderDetails.class)
    private List<String> userProducts;

    @Column(name = "sum of order")
    @JsonView(Views.OrderSummary.class)
    @NotNull(message = "Сумма заказа обязательна")
    private BigDecimal sumOfOrder;

    @JsonView(Views.OrderSummary.class)
    private Status status;
}
