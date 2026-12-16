package com.prorenta.financeservice.controller;

import com.prorenta.financeservice.model.dto.CategoryResponseDto;
import com.prorenta.financeservice.model.dto.CreateCategoryRequestDto;
import com.prorenta.financeservice.model.dto.ErrorDto;
import com.prorenta.financeservice.model.dto.GetAllCategoriesResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Categories", description = "Операции с категориями")
@RequestMapping("api/v1/categories")
public interface CategoryController {

    @PostMapping
    @Operation(
            summary = "Создание категории",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для создания категории",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = CreateCategoryRequestDto.class),
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    name = "Пример JSON для запроса",
                                    value = """
                                            "name" : "Еда",
                                            "type" : "EXPENSE"
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Успешное создание категории",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CategoryResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка в запросе",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<CategoryResponseDto> createCategory(
            @Valid @RequestBody CreateCategoryRequestDto request
    );

    @GetMapping
    @Operation(
            summary = "Получение всех категорий пользователя"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешное получение категорий",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GetAllCategoriesResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка в запросе",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<GetAllCategoriesResponseDto> getCategories();

    @GetMapping("/deleted")
    @Operation(summary = "Получение удаленных категорий пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успешное получение удаленных категорий",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GetAllCategoriesResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка в запросе",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)))
    })
    ResponseEntity<GetAllCategoriesResponseDto> getDeletedCategories();

    @DeleteMapping("/{categoryId}")
    @Operation(summary = "Удаление категории")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Категория успешно удалена"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Невалидный формат ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    ResponseEntity<Void> softRemoveCategory(
            @PathVariable UUID categoryId
    );

    @PutMapping("/{categoryId}/restore")
    @Operation(summary = "Восстановление удаленной категории")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Категория успешно восстановлена"),
            @ApiResponse(responseCode = "404", description = "Удаленная категория не найдена",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class))),
            @ApiResponse(responseCode = "409", description = "У пользователя уже есть категория с таким именем",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorDto.class)))
    })
    ResponseEntity<Void> restoreCategory(@PathVariable UUID categoryId);
}
