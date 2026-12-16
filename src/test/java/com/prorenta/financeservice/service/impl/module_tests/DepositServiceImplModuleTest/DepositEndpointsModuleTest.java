package com.prorenta.financeservice.service.impl.module_tests.DepositServiceImplModuleTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prorenta.financeservice.controller.impl.DepositControllerImpl;
import com.prorenta.financeservice.exception.GlobalExceptionHandler;
import com.prorenta.financeservice.factory.CurrencyDataFactory;
import com.prorenta.financeservice.factory.DepositDataFactory;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.mapper.DepositMapperImpl;
import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import com.prorenta.financeservice.model.entity.Currency;
import com.prorenta.financeservice.model.entity.Deposit;
import com.prorenta.financeservice.repository.DepositRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.CurrencyService;
import com.prorenta.financeservice.service.impl.DepositServiceImpl;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest
@ContextConfiguration(
        classes = {
                DepositControllerImpl.class,
                DepositServiceImpl.class,
                DepositMapperImpl.class,
                GlobalExceptionHandler.class
        }
)
public class DepositEndpointsModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DepositRepository depositRepository;

    @MockitoBean
    private CurrencyService currencyService;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    @SneakyThrows
    @DisplayName("Получение депозита: успешно")
    public void getDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Deposit deposit = DepositDataFactory.createDefaultDeposit(
                UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency());
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(deposit));

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        DepositResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), DepositResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.id()).isEqualTo(DepositDataFactory.DEFAULT_DEPOSIT_ID);
        Assertions.assertThat(actual.amount()).isEqualByComparingTo("1000.00");
        Assertions.assertThat(actual.currencyId()).isEqualTo(CurrencyDataFactory.DEFAULT_CURRENCY_ID);
    }

    @Test
    @SneakyThrows
    @DisplayName("Получение депозита: депозит не найден у пользователя")
    public void getDepositNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }

    @Test
    @SneakyThrows
    @DisplayName("Получение списка депозитов пользователя: успешно")
    public void getCurrentUserDepositsSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findAllByUserId(UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(List.of(DepositDataFactory.createDefaultDeposit(
                        UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency())));

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        ListDepositsResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), ListDepositsResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.deposits()).hasSize(1);
        Assertions.assertThat(actual.deposits().getFirst().id()).isEqualTo(DepositDataFactory.DEFAULT_DEPOSIT_ID);
    }

    @Test
    @SneakyThrows
    @DisplayName("Получение списка депозитов пользователя: список пуст")
    public void getCurrentUserDepositsEmpty() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findAllByUserId(UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(List.of());

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        ListDepositsResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), ListDepositsResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.deposits()).isEmpty();
    }

    @Test
    @SneakyThrows
    @DisplayName("PATCH суммы процентов: сумма добавлена к депозиту")
    public void patchDepositAddsUserProvidedInterestAmount() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Deposit deposit = DepositDataFactory.createDefaultDeposit(
                UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency());
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(deposit));
        Mockito.when(depositRepository.save(Mockito.any(Deposit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{\"monthlyInterestAmount\": 17.35}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        DepositResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), DepositResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.amount()).isEqualByComparingTo("1017.35");
    }

    static Stream<String> invalidInterestAmounts() {
        return Stream.of("-1.00", "1.001", "10000000000000.00");
    }

    @ParameterizedTest
    @MethodSource("invalidInterestAmounts")
    @SneakyThrows
    @DisplayName("PATCH суммы процентов: некорректная сумма отклонена")
    public void patchDepositRejectsInvalidInterestAmount(String interestAmount) {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{\"monthlyInterestAmount\": " + interestAmount + "}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

    @Test
    @SneakyThrows
    @DisplayName("PATCH суммы процентов: сумма не передана")
    public void patchDepositRejectsMissingInterestAmount() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

    @Test
    @SneakyThrows
    @DisplayName("PATCH суммы процентов: депозит не найден у пользователя")
    public void patchDepositNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{\"monthlyInterestAmount\": 17.35}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

    @Test
    @SneakyThrows
    @DisplayName("Получение оценки процентов: успешно")
    public void getMonthlyInterestEstimateSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.of(DepositDataFactory.createDefaultDeposit(
                        UserInfoDataFactory.DEFAULT_USER_ID, CurrencyDataFactory.createDefaultCurrency())));

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}/monthly-interest", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        MonthlyInterestEstimateDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), MonthlyInterestEstimateDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.estimatedInterestAmount()).isEqualByComparingTo("10.00");
    }

    @Test
    @SneakyThrows
    @DisplayName("Получение оценки процентов: депозит не найден у пользователя")
    public void getMonthlyInterestEstimateNotFound() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Mockito.when(depositRepository.findByIdAndUserId(DepositDataFactory.DEFAULT_DEPOSIT_ID, UserInfoDataFactory.DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}/monthly-interest", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }

    @Test
    @SneakyThrows
    @DisplayName("Создание депозита: успешно")
    public void createDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        Currency currency = CurrencyDataFactory.createDefaultCurrency();
        Mockito.when(currencyService.findById(currency.getId())).thenReturn(currency);
        Mockito.when(depositRepository.save(Mockito.any(Deposit.class))).thenAnswer(invocation -> {
            Deposit deposit = invocation.getArgument(0);
            deposit.setId(DepositDataFactory.DEFAULT_DEPOSIT_ID);
            return deposit;
        });
        CreateDepositRequestDto request = DepositDataFactory.createDefaultDepositRequestDto(currency.getId());

        // When
        MvcResult result = mockMvc.perform(post("/api/v1/deposits")
                        .content(objectMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        DepositResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), DepositResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.CREATED.value());
        Assertions.assertThat(actual.id()).isEqualTo(DepositDataFactory.DEFAULT_DEPOSIT_ID);
        Assertions.assertThat(actual.amount()).isEqualByComparingTo("1000.00");
    }

    @Test
    @SneakyThrows
    @DisplayName("Создание депозита: обязательные поля не заданы")
    public void createDepositRejectsMissingRequiredFields() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId())
                .thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(post("/api/v1/deposits")
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        Mockito.verify(depositRepository, Mockito.never()).save(Mockito.any(Deposit.class));
    }

}
