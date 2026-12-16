package com.prorenta.financeservice.model.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
public record DepositResponseDto(
        UUID id,
        String name,
        BigDecimal amount,
        UUID currencyId,
        BigDecimal interestRate,
        OffsetDateTime createdAt,
        OffsetDateTime completionAt
) {
}
