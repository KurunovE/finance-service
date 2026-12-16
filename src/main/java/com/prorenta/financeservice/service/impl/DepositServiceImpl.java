package com.prorenta.financeservice.service.impl;

import com.prorenta.financeservice.exception.DepositNotFoundException;
import com.prorenta.financeservice.mapper.DepositMapper;
import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositPatchRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import com.prorenta.financeservice.model.entity.Currency;
import com.prorenta.financeservice.model.entity.Deposit;
import com.prorenta.financeservice.repository.DepositRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.CurrencyService;
import com.prorenta.financeservice.service.DepositService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepositServiceImpl implements DepositService {

    private static final BigDecimal PERCENT_DIVISOR = BigDecimal.valueOf(100);
    private static final BigDecimal MONTHS_PER_YEAR = BigDecimal.valueOf(12);

    private final CurrencyService currencyService;
    private final DepositRepository depositRepository;
    private final CurrentUserProvider currentUserProvider;
    private final DepositMapper depositMapper;

    @Override
    @Transactional
    public DepositResponseDto createDeposit(CreateDepositRequestDto dto) {
        UUID userId = currentUserProvider.getCurrentUserId();

        log.debug("Создание депозита: userId={}, currencyId={}, amount={}",
                userId, dto.currencyId(), dto.amount());

        Currency currency = currencyService.findById(dto.currencyId());

        Deposit deposit = Deposit.builder()
                .userId(userId)
                .name(dto.name())
                .amount(dto.amount())
                .currency(currency)
                .interestRate(dto.interestRate())
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .completionAt(dto.completionAt())
                .build();

        Deposit savedDeposit = depositRepository.save(deposit);

        log.info("Депозит успешно сохранен: depositId={}, userId={}", savedDeposit.getId(), userId);

        return depositMapper.mapDepositToDepositResponseDto(savedDeposit);
    }

    @Override
    @Transactional(readOnly = true)
    public DepositResponseDto getDeposit(UUID depositId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        log.debug("Получение депозита: depositId={}, userId={}", depositId, userId);

        Deposit deposit = depositRepository.findByIdAndUserId(depositId, userId)
                .orElseThrow(() -> new DepositNotFoundException(
                        "Депозит с id=" + depositId + " не найден"
                ));

        return depositMapper.mapDepositToDepositResponseDto(deposit);
    }

    @Override
    @Transactional(readOnly = true)
    public ListDepositsResponseDto getCurrentUserDeposits() {
        UUID userId = currentUserProvider.getCurrentUserId();

        log.debug("Получение списка депозитов: userId={}", userId);

        List<DepositResponseDto> deposits = depositRepository.findAllByUserId(userId).stream()
                .map(depositMapper::mapDepositToDepositResponseDto)
                .toList();

        return ListDepositsResponseDto.builder()
                .deposits(deposits)
                .build();
    }

    @Override
    @Transactional
    public DepositResponseDto patchDeposit(UUID depositId, DepositPatchRequestDto dto) {
        Deposit deposit = findCurrentUserDeposit(depositId);
        deposit.setAmount(deposit.getAmount().add(dto.monthlyInterestAmount()));

        Deposit updatedDeposit = depositRepository.save(deposit);

        log.info("Сумма процентов добавлена к депозиту: depositId={}, interest={}, amount={}",
                depositId, dto.monthlyInterestAmount(), updatedDeposit.getAmount());

        return depositMapper.mapDepositToDepositResponseDto(updatedDeposit);
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlyInterestEstimateDto getMonthlyInterestEstimate(UUID depositId) {
        Deposit deposit = findCurrentUserDeposit(depositId);
        BigDecimal estimatedInterestAmount = calculateMonthlyInterest(deposit);

        log.debug("Ориентировочная сумма процентов рассчитана: depositId={}, amount={}",
                depositId, estimatedInterestAmount);

        return MonthlyInterestEstimateDto.builder()
                .estimatedInterestAmount(estimatedInterestAmount)
                .build();
    }

    private Deposit findCurrentUserDeposit(UUID depositId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        log.debug("Поиск депозита пользователя: depositId={}, userId={}", depositId, userId);

        return depositRepository.findByIdAndUserId(depositId, userId)
                .orElseThrow(() -> new DepositNotFoundException(
                        "Депозит с id=" + depositId + " не найден"
                ));
    }

    private BigDecimal calculateMonthlyInterest(Deposit deposit) {
        return deposit.getAmount()
                .multiply(deposit.getInterestRate())
                .divide(PERCENT_DIVISOR.multiply(MONTHS_PER_YEAR), 2, RoundingMode.HALF_UP);
    }
}
