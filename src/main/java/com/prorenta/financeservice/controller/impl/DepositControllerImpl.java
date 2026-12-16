package com.prorenta.financeservice.controller.impl;

import com.prorenta.financeservice.controller.DepositController;
import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositPatchRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.DepositService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class DepositControllerImpl implements DepositController {

    private final DepositService depositService;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public ResponseEntity<DepositResponseDto> createDeposit(CreateDepositRequestDto request) {
        log.debug("Запрос на создание депозита: userId={}, currencyId={}, amount={}",
                currentUserProvider.getCurrentUserId(), request.currencyId(), request.amount());
        DepositResponseDto deposit = depositService.createDeposit(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(deposit);
    }

    @Override
    public ResponseEntity<DepositResponseDto> getDeposit(UUID depositId) {
        log.debug("Запрос на получение депозита: depositId={}, userId={}",
                depositId, currentUserProvider.getCurrentUserId());

        return ResponseEntity.ok(depositService.getDeposit(depositId));
    }

    @Override
    public ResponseEntity<ListDepositsResponseDto> getCurrentUserDeposits() {
        log.debug("Запрос на получение списка депозитов: userId={}",
                currentUserProvider.getCurrentUserId());

        return ResponseEntity.ok(depositService.getCurrentUserDeposits());
    }

    @Override
    public ResponseEntity<DepositResponseDto> patchDeposit(
            UUID depositId,
            DepositPatchRequestDto request
    ) {
        log.debug("Запрос на добавление процентов к депозиту: depositId={}, interest={}",
                depositId, request.monthlyInterestAmount());

        return ResponseEntity.ok(depositService.patchDeposit(depositId, request));
    }

    @Override
    public ResponseEntity<MonthlyInterestEstimateDto> getMonthlyInterestEstimate(UUID depositId) {
        log.debug("Запрос на расчёт ориентировочных процентов: depositId={}", depositId);

        return ResponseEntity.ok(depositService.getMonthlyInterestEstimate(depositId));
    }
}
