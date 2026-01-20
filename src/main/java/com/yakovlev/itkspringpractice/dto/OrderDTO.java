package com.yakovlev.itkspringpractice.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    @NotNull(message = "ID покупателя обязателен")
    private Long customerId;

    @NotEmpty(message = "Список продуктов не может быть пустым")
    private List<Long> productIds = new ArrayList<>();

    @NotBlank(message = "Адрес доставки обязателен")
    @Size(min = 5, max = 500, message = "Адрес доставки должен быть от 5 до 500 символов")
    private String shippingAddress;

    @NotNull(message = "Общая стоимость обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Общая стоимость должна быть больше 0")
    @Digits(integer = 10, fraction = 2, message = "Общая стоимость должна иметь не более 10 цифр до запятой и 2 после")
    private BigDecimal totalPrice;

    @NotBlank(message = "Статус заказа обязателен")
    @Pattern(regexp = "^(PENDING|PROCESSING|SHIPPED|DELIVERED|CANCELLED)$",
            message = "Статус заказа должен быть одним из: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED")
    private String orderStatus = "PENDING";
}