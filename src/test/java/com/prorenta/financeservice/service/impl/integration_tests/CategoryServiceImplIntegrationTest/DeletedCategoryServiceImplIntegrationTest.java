package com.prorenta.financeservice.service.impl.integration_tests.CategoryServiceImplIntegrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.model.dto.GetAllCategoriesResponseDto;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.impl.integration_tests.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

class DeletedCategoryServiceImplIntegrationTest extends AbstractIntegrationTest {

    private static final UUID CATEGORY_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_category.sql"},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void deletedCategoryCanBeListedAndRestoredThroughEndpoints() throws Exception {
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        var deleteResult = mockMvc.perform(delete("/api/v1/categories/{categoryId}", CATEGORY_ID)).andReturn();
        assertThat(deleteResult.getResponse().getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());

        var deletedResult = mockMvc.perform(get("/api/v1/categories/deleted")).andReturn();
        assertThat(deletedResult.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        GetAllCategoriesResponseDto deletedCategories = objectMapper.readValue(
                deletedResult.getResponse().getContentAsString(), GetAllCategoriesResponseDto.class);
        assertThat(deletedCategories.categories()).hasSize(1);
        assertThat(deletedCategories.categories().getFirst().id()).isEqualTo(CATEGORY_ID);

        var restoreResult = mockMvc.perform(put("/api/v1/categories/{categoryId}/restore", CATEGORY_ID)).andReturn();
        assertThat(restoreResult.getResponse().getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());

        var activeResult = mockMvc.perform(get("/api/v1/categories")).andReturn();
        GetAllCategoriesResponseDto activeCategories = objectMapper.readValue(
                activeResult.getResponse().getContentAsString(), GetAllCategoriesResponseDto.class);
        assertThat(activeResult.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        assertThat(activeCategories.categories()).hasSize(1);
        assertThat(activeCategories.categories().getFirst().id()).isEqualTo(CATEGORY_ID);
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/insert_category.sql"},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void restoreEndpointReturnsNotFoundForActiveCategory() throws Exception {
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(UserInfoDataFactory.DEFAULT_USER_ID);

        var result = mockMvc.perform(put("/api/v1/categories/{categoryId}/restore", CATEGORY_ID)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
    }
}
