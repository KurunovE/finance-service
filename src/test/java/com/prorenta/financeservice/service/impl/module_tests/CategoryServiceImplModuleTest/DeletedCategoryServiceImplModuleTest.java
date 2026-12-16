package com.prorenta.financeservice.service.impl.module_tests.CategoryServiceImplModuleTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prorenta.financeservice.exception.GlobalExceptionHandler;
import com.prorenta.financeservice.factory.CategoryDataFactory;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.mapper.CategoryMapperImpl;
import com.prorenta.financeservice.model.entity.Category;
import com.prorenta.financeservice.repository.CategoryRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@WebMvcTest
@ContextConfiguration(classes = {com.prorenta.financeservice.controller.impl.CategoryControllerImpl.class,
        CategoryServiceImpl.class, CategoryMapperImpl.class, GlobalExceptionHandler.class})
class DeletedCategoryServiceImplModuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    void getDeletedCategoriesEndpointReturnsDeletedCategories() throws Exception {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(categoryRepository.findAllDeletedByUserId(userId)).thenReturn(List.of(category));

        var result = mockMvc.perform(get("/api/v1/categories/deleted")).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.OK.value());
        var response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(response.path("categories")).hasSize(1);
        assertThat(response.path("categories").get(0).path("id").asText()).isEqualTo(category.getId().toString());
    }

    @Test
    void restoreCategoryEndpointReturnsNoContent() throws Exception {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        var categoryId = CategoryDataFactory.DEFAULT_CATEGORY_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(categoryRepository.findByIdAndUserIdAndIsDeletedTrue(categoryId, userId)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByUserIdAndNameAndIsDeletedFalse(userId, category.getName())).thenReturn(false);
        when(categoryRepository.restoreCategoryById(categoryId, userId)).thenReturn(1);

        var result = mockMvc.perform(put("/api/v1/categories/{categoryId}/restore", categoryId)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());
        verify(categoryRepository).restoreCategoryById(categoryId, userId);
    }

    @Test
    void restoreCategoryEndpointReturnsConflictForDuplicate() throws Exception {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        var categoryId = CategoryDataFactory.DEFAULT_CATEGORY_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(categoryRepository.findByIdAndUserIdAndIsDeletedTrue(categoryId, userId)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByUserIdAndNameAndIsDeletedFalse(userId, category.getName())).thenReturn(true);

        var result = mockMvc.perform(put("/api/v1/categories/{categoryId}/restore", categoryId)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        verify(categoryRepository, never()).restoreCategoryById(categoryId, userId);
    }
}
