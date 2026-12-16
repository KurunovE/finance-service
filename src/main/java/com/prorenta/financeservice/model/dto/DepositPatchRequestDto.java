package com.prorenta.financeservice.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DepositPatchRequestDto(
        @NotNull(message = "Сумма процентов обязательна")
        @DecimalMin(value = "0.00", message = "Сумма процентов не может быть отрицательной")
        @Digits(integer = 13, fraction = 2,
                message = "Сумма процентов должна содержать не более 13 целых и 2 дробных цифр")
        BigDecimal monthlyInterestAmount
) {
}
