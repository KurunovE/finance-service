package com.prorenta.financeservice.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
public record CreateDepositRequestDto(

        @Size(max = 30, message = "Название депозита не может превышать 30 символов")
        String name,

        @NotNull(message = "Сумма депозита обязательна")
        @DecimalMin(value = "0.01", message = "Сумма депозита должна быть больше нуля")
        @Digits(integer = 13, fraction = 2, message = "Сумма депозита должна содержать не более 13 целых и 2 дробных цифр")
        BigDecimal amount,

        @NotNull(message = "Валюта обязательна")
        UUID currencyId,

        @NotNull(message = "Процентная ставка обязательна")
        @DecimalMin(value = "0.00", message = "Процентная ставка не может быть отрицательной")
        @Digits(integer = 3, fraction = 2, message = "Процентная ставка должна содержать не более 3 целых и 2 дробных цифр")
        BigDecimal interestRate,

        @NotNull(message = "Дата окончания депозита обязательна")
        OffsetDateTime completionAt
) {
}
