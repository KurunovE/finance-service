package com.prorenta.financeservice.service;

import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositPatchRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;

import java.util.UUID;

public interface DepositService {

    DepositResponseDto createDeposit(CreateDepositRequestDto dto);

    DepositResponseDto getDeposit(UUID depositId);

    ListDepositsResponseDto getCurrentUserDeposits();

    DepositResponseDto patchDeposit(UUID depositId, DepositPatchRequestDto dto);

    MonthlyInterestEstimateDto getMonthlyInterestEstimate(UUID depositId);
}
