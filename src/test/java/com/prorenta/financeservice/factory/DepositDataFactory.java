package com.prorenta.financeservice.factory;

import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.entity.Currency;
import com.prorenta.financeservice.model.entity.Deposit;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class DepositDataFactory {

    public static final UUID DEFAULT_DEPOSIT_ID = UUID.fromString("66666666-6666-6666-6666-666666666666");
    public static final String DEFAULT_DEPOSIT_NAME = "Накопительный";
    public static final BigDecimal DEFAULT_DEPOSIT_AMOUNT = new BigDecimal("1000.00");
    public static final BigDecimal DEFAULT_DEPOSIT_INTEREST_RATE = new BigDecimal("12.00");
    public static final OffsetDateTime DEFAULT_CREATED_AT = OffsetDateTime.parse("2026-01-01T00:00:00Z");
    public static final OffsetDateTime DEFAULT_COMPLETION_AT = OffsetDateTime.parse("2027-01-01T00:00:00Z");

    public static Deposit createDefaultDeposit(UUID userId, Currency currency) {
        return Deposit.builder()
                .id(DEFAULT_DEPOSIT_ID)
                .userId(userId)
                .name(DEFAULT_DEPOSIT_NAME)
                .amount(DEFAULT_DEPOSIT_AMOUNT)
                .currency(currency)
                .interestRate(DEFAULT_DEPOSIT_INTEREST_RATE)
                .createdAt(DEFAULT_CREATED_AT)
                .completionAt(DEFAULT_COMPLETION_AT)
                .build();
    }

    public static CreateDepositRequestDto createDefaultDepositRequestDto(UUID currencyId) {
        return CreateDepositRequestDto.builder()
                .name(DEFAULT_DEPOSIT_NAME)
                .amount(DEFAULT_DEPOSIT_AMOUNT)
                .currencyId(currencyId)
                .interestRate(DEFAULT_DEPOSIT_INTEREST_RATE)
                .completionAt(DEFAULT_COMPLETION_AT)
                .build();
    }
}
