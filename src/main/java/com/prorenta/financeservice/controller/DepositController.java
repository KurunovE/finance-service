package com.prorenta.financeservice.controller;

import com.prorenta.financeservice.model.dto.CreateDepositRequestDto;
import com.prorenta.financeservice.model.dto.DepositPatchRequestDto;
import com.prorenta.financeservice.model.dto.DepositResponseDto;
import com.prorenta.financeservice.model.dto.ErrorDto;
import com.prorenta.financeservice.model.dto.ListDepositsResponseDto;
import com.prorenta.financeservice.model.dto.MappingErrorDto;
import com.prorenta.financeservice.model.dto.MonthlyInterestEstimateDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Tag(name = "Deposits", description = "Операции с депозитами")
@RequestMapping("api/v1/deposits")
public interface DepositController {

    @PostMapping
    @Operation(
            summary = "Создание депозита",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для создания депозита",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = CreateDepositRequestDto.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Пример JSON для запроса",
                                    value = """
                                            {
                                                "name": "Накопительный",
                                                "amount": 100000.00,
                                                "currencyId": "33333333-3333-3333-3333-333333333333",
                                                "interestRate": 12.00,
                                                "completionAt": "2027-12-31T00:00:00Z"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Депозит успешно создан",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DepositResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации запроса",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(oneOf = {MappingErrorDto.class, ErrorDto.class})
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Валюта не найдена",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<DepositResponseDto> createDeposit(
            @Valid @RequestBody CreateDepositRequestDto request
    );

    @GetMapping("/{depositId}")
    @Operation(summary = "Получение депозита по ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Депозит успешно получен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DepositResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Невалидный формат ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Депозит не найден",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<DepositResponseDto> getDeposit(
            @Parameter(description = "ID депозита", required = true)
            @PathVariable UUID depositId
    );

    @GetMapping
    @Operation(summary = "Получение списка депозитов текущего пользователя")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Список депозитов успешно получен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ListDepositsResponseDto.class)
                    )
            )
    })
    ResponseEntity<ListDepositsResponseDto> getCurrentUserDeposits();

    @PatchMapping("/{depositId}")
    @Operation(
            summary = "Добавление точной суммы процентов к депозиту",
            description = "Сумму процентов за месяц указывает пользователь. Сервер прибавляет её к текущей сумме депозита.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Точная сумма процентов, которую нужно добавить",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = DepositPatchRequestDto.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Пример добавления процентов",
                                    value = """
                                            {
                                                "monthlyInterestAmount": 1250.50
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Сумма процентов добавлена",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DepositResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Сумма процентов не прошла валидацию или ID имеет неверный формат",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(oneOf = {MappingErrorDto.class, ErrorDto.class})
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Депозит не найден",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<DepositResponseDto> patchDeposit(
            @Parameter(description = "ID депозита", required = true)
            @PathVariable UUID depositId,
            @Valid @RequestBody DepositPatchRequestDto request
    );

    @GetMapping("/{depositId}/monthly-interest")
    @Operation(
            summary = "Получение ориентировочной суммы процентов за месяц",
            description = "Возвращает приблизительную оценку. Точную сумму процентов пользователь вводит при обновлении депозита."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Оценка процентов успешно получена",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MonthlyInterestEstimateDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Невалидный формат ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Депозит не найден",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<MonthlyInterestEstimateDto> getMonthlyInterestEstimate(
            @Parameter(description = "ID депозита", required = true)
            @PathVariable UUID depositId
    );
}
