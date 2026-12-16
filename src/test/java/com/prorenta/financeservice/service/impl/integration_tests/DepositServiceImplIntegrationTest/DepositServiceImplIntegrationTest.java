package com.prorenta.financeservice.service.impl.integration_tests.DepositServiceImplIntegrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prorenta.financeservice.factory.DepositDataFactory;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import com.prorenta.financeservice.repository.DepositRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.impl.integration_tests.AbstractIntegrationTest;
import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class DepositServiceImplIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DepositRepository depositRepository;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("Получение депозита: успешно")
    public void getDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        DepositResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), DepositResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.id()).isEqualTo(DepositDataFactory.DEFAULT_DEPOSIT_ID);
        Assertions.assertThat(actual.currencyId()).isEqualTo(UUID.fromString("33333333-3333-3333-3333-333333333333"));
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @DisplayName("Получение чужого депозита: 404")
    public void getOtherUsersDepositNotFound() throws Exception {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UUID.randomUUID());

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("Получение списка депозитов пользователя: успешно")
    public void getCurrentUserDepositsSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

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
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("Получение списка депозитов пользователя: пустой список")
    public void getCurrentUserDepositsEmpty() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UUID.randomUUID());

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
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("PATCH суммы процентов: сумма сохранена в БД")
    public void patchDepositAddsExactInterestAmount() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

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
        Assertions.assertThat(depositRepository.findById(DepositDataFactory.DEFAULT_DEPOSIT_ID)
                .orElseThrow().getAmount()).isEqualByComparingTo("1017.35");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @DisplayName("PATCH суммы процентов: отрицательная сумма отклонена без изменения депозита")
    public void patchDepositRejectsNegativeAmountWithoutChangingDeposit() throws Exception {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{\"monthlyInterestAmount\": -1.00}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        Assertions.assertThat(depositRepository.findById(DepositDataFactory.DEFAULT_DEPOSIT_ID)
                .orElseThrow().getAmount()).isEqualByComparingTo("1000.00");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @DisplayName("PATCH чужого депозита: 404 и сумма не изменена")
    public void patchOtherUsersDepositNotFound() throws Exception {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UUID.randomUUID());

        // When
        MvcResult result = mockMvc.perform(patch("/api/v1/deposits/{depositId}", DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .content("{\"monthlyInterestAmount\": 17.35}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        Assertions.assertThat(depositRepository.findById(DepositDataFactory.DEFAULT_DEPOSIT_ID)
                .orElseThrow().getAmount()).isEqualByComparingTo("1000.00");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("Получение оценки процентов: успешно")
    public void getMonthlyInterestEstimateSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}/monthly-interest",
                        DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        MonthlyInterestEstimateDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), MonthlyInterestEstimateDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        Assertions.assertThat(actual.estimatedInterestAmount()).isEqualByComparingTo("10.00");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @DisplayName("Получение оценки процентов по чужому депозиту: 404")
    public void getMonthlyInterestEstimateForOtherUserNotFound() throws Exception {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UUID.randomUUID());

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/deposits/{depositId}/monthly-interest",
                        DepositDataFactory.DEFAULT_DEPOSIT_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @SneakyThrows
    @DisplayName("Создание депозита: успешно сохраняет депозит")
    public void createDepositSuccessfully() {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);
        CreateDepositRequestDto request = DepositDataFactory.createDefaultDepositRequestDto(
                UUID.fromString("33333333-3333-3333-3333-333333333333"));

        // When
        MvcResult result = mockMvc.perform(post("/api/v1/deposits")
                        .content(objectMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        DepositResponseDto actual = objectMapper.readValue(
                result.getResponse().getContentAsString(), DepositResponseDto.class);
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.CREATED.value());
        Assertions.assertThat(actual.amount()).isEqualByComparingTo("1000.00");
        Assertions.assertThat(depositRepository.findById(actual.id())).isPresent();
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_deposit.sql"})
    @DisplayName("Создание депозита: обязательные поля не заданы")
    public void createDepositRejectsMissingFields() throws Exception {
        // Given
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        // When
        MvcResult result = mockMvc.perform(post("/api/v1/deposits")
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Then
        Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        Assertions.assertThat(depositRepository.findAllByUserId(UserInfoDataFactory.DEFAULT_USER_ID)).hasSize(1);
    }
}
