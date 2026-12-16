package com.prorenta.financeservice.model.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record MonthlyInterestEstimateDto(
        BigDecimal estimatedInterestAmount
) {
}
