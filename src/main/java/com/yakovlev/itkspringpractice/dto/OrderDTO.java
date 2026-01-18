package com.yakovlev.itkspringpractice.dto;

import com.yakovlev.itkspringpractice.model.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by alexi on 18.01.2026
 */

@Getter
@Setter
public class OrderDTO {

    @NotNull(message = "Сумма заказа обязательна")
    @Min(value = 0, message = "Сумма заказа должна быть положительной")
    private BigDecimal sumOfOrder;

    private Status status;

    private List<String> userProducts;

    @NotNull(message = "ID пользователя обязательно")
    private Long userId;
}
