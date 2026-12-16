package com.prorenta.financeservice.service.impl.unit_tests.DepositServiceImplUnitTest;

import com.prorenta.financeservice.exception.DepositNotFoundException;
import com.prorenta.financeservice.exception.CurrencyNotFoundException;
import com.prorenta.financeservice.factory.CurrencyDataFactory;
import com.prorenta.financeservice.factory.DepositDataFactory;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.mapper.DepositMapperImpl;
import com.prorenta.financeservice.model.dto.DepositPatchRequestDto;
import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import com.prorenta.financeservice.model.entity.Deposit;
import com.prorenta.financeservice.model.entity.Currency;
import com.prorenta.financeservice.repository.DepositRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.CurrencyService;
import com.prorenta.financeservice.service.DepositService;
import com.prorenta.financeservice.service.impl.DepositServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(
        classes = {
                DepositServiceImpl.class,
                DepositMapperImpl.class
        }
)
public class DepositServiceImplUnitTest {

    @Autowired
    private DepositService depositService;

    @MockitoBean
    private CurrencyService currencyService;

    @MockitoBean
    private DepositRepository depositRepository;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    @DisplayName("Создание депозита: успешно")
    public void createDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Currency currency = CurrencyDataFactory.createDefaultCurrency();
        Mockito.when(currencyService.findById(currency.getId())).thenReturn(currency);
        Mockito.when(depositRepository.save(Mockito.any(Deposit.class))).thenAnswer(invocation -> {
            Deposit deposit = invocation.getArgument(0);
            deposit.setId(DepositDataFactory.DEFAULT_DEPOSIT_ID);
            return deposit;
        });
        CreateDepositRequestDto request = DepositDataFactory.createDefaultDepositRequestDto(currency.getId());

        // When
        DepositResponseDto actual = depositService.createDeposit(request);

        // Then
        Assertions.assertEquals(DepositDataFactory.DEFAULT_DEPOSIT_ID, actual.id());
        Assertions.assertEquals(CurrencyDataFactory.DEFAULT_CURRENCY_ID, actual.currencyId());
    }

    @Test
    @DisplayName("Создание депозита: валюта не найдена")
    public void createDepositCurrencyNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(currencyService.findById(CurrencyDataFactory.DEFAULT_CURRENCY_ID))
                .thenThrow(new CurrencyNotFoundException("Валюта не найдена"));
        CreateDepositRequestDto request = DepositDataFactory.createDefaultDepositRequestDto(
                CurrencyDataFactory.DEFAULT_CURRENCY_ID);

        // When / Then
        Assertions.assertThrows(CurrencyNotFoundException.class, () -> depositService.createDeposit(request));
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

    @Test
    @DisplayName("Получение депозита: успешно")
    public void getDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Deposit deposit = DepositDataFactory.createDefaultDeposit(
                UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency());
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(deposit));

        // When
        DepositResponseDto actual = depositService.getDeposit(DepositDataFactory.DEFAULT_DEPOSIT_ID);

        // Then
        Assertions.assertEquals(DepositDataFactory.DEFAULT_DEPOSIT_ID, actual.id());
        Assertions.assertEquals(CurrencyDataFactory.DEFAULT_CURRENCY_ID, actual.currencyId());
    }

    @Test
    @DisplayName("Получение депозита: чужой или отсутствующий депозит не найден")
    public void getDepositNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When / Then
        Assertions.assertThrows(DepositNotFoundException.class,
                () -> depositService.getDeposit(DepositDataFactory.DEFAULT_DEPOSIT_ID));
    }

    @Test
    @DisplayName("Получение списка депозитов: успешно")
    public void getCurrentUserDepositsSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findAllByUserId(UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(List.of(DepositDataFactory.createDefaultDeposit(
                        UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency())));

        // When
        ListDepositsResponseDto actual = depositService.getCurrentUserDeposits();

        // Then
        Assertions.assertEquals(1, actual.deposits().size());
        Assertions.assertEquals(DepositDataFactory.DEFAULT_DEPOSIT_ID, actual.deposits().getFirst().id());
    }

    @Test
    @DisplayName("Получение списка депозитов: список пуст")
    public void getCurrentUserDepositsEmpty() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findAllByUserId(UserInfoDataFactory.DEFAULT_USER_ID)).thenReturn(List.of());

        // When
        ListDepositsResponseDto actual = depositService.getCurrentUserDeposits();

        // Then
        Assertions.assertNotNull(actual.deposits());
        Assertions.assertTrue(actual.deposits().isEmpty());
    }

    @Test
    @DisplayName("Изменение суммы депозита: точная сумма процентов добавлена")
    public void patchDepositAddsExactInterestAmount() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Deposit deposit = DepositDataFactory.createDefaultDeposit(
                UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency());
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(deposit));
        Mockito.when(depositRepository.save(Mockito.any(Deposit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        DepositPatchRequestDto request = new DepositPatchRequestDto(new BigDecimal("17.35"));

        // When
        DepositResponseDto actual = depositService.patchDeposit(DepositDataFactory.DEFAULT_DEPOSIT_ID, request);

        // Then
        Assertions.assertEquals(0, new BigDecimal("1017.35").compareTo(actual.amount()));
        Assertions.assertEquals(0, new BigDecimal("1017.35").compareTo(deposit.getAmount()));
    }

    @Test
    @DisplayName("Изменение суммы депозита: депозит не найден")
    public void patchDepositNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When / Then
        Assertions.assertThrows(DepositNotFoundException.class,
                () -> depositService.patchDeposit(DepositDataFactory.DEFAULT_DEPOSIT_ID,
                        new DepositPatchRequestDto(new BigDecimal("17.35"))));
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

    @Test
    @DisplayName("Получение оценки процентов: рассчитано ориентировочное значение")
    public void getMonthlyInterestEstimateSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(DepositDataFactory.createDefaultDeposit(
                        UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency())));

        // When
        MonthlyInterestEstimateDto actual = depositService.getMonthlyInterestEstimate(
                DepositDataFactory.DEFAULT_DEPOSIT_ID);

        // Then
        Assertions.assertEquals(0, new BigDecimal("10.00").compareTo(actual.estimatedInterestAmount()));
    }

    @Test
    @DisplayName("Получение оценки процентов: депозит не найден")
    public void getMonthlyInterestEstimateNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(
                        DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When / Then
        Assertions.assertThrows(DepositNotFoundException.class,
                () -> depositService.getMonthlyInterestEstimate(DepositDataFactory.DEFAULT_DEPOSIT_ID));
    }

}
