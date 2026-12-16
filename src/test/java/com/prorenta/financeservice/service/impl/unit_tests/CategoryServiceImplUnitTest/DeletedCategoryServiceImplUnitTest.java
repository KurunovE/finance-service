package com.prorenta.financeservice.service.impl.unit_tests.CategoryServiceImplUnitTest;

import com.prorenta.financeservice.exception.CategoryAlreadyExistsException;
import com.prorenta.financeservice.exception.CategoryNotFoundException;
import com.prorenta.financeservice.factory.CategoryDataFactory;
import com.prorenta.financeservice.factory.UserInfoDataFactory;
import com.prorenta.financeservice.mapper.CategoryMapperImpl;
import com.prorenta.financeservice.model.entity.Category;
import com.prorenta.financeservice.repository.CategoryRepository;
import com.prorenta.financeservice.security.CurrentUserProvider;
import com.prorenta.financeservice.service.CategoryService;
import com.prorenta.financeservice.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CategoryServiceImpl.class, CategoryMapperImpl.class})
class DeletedCategoryServiceImplUnitTest {

    @Autowired
    private CategoryService categoryService;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    void getDeletedCategoriesReturnsCurrentUsersCategories() {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        Mockito.when(categoryRepository.findAllDeletedByUserId(userId)).thenReturn(List.of(category));

        var result = categoryService.getCurrentUserDeletedCategories();

        org.assertj.core.api.Assertions.assertThat(result.categories()).hasSize(1);
        org.assertj.core.api.Assertions.assertThat(result.categories().getFirst().id()).isEqualTo(category.getId());
        Mockito.verify(categoryRepository).findAllDeletedByUserId(userId);
    }

    @Test
    void restoreCategoryRestoresDeletedCategoryWhenNameIsAvailable() {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        var categoryId = CategoryDataFactory.DEFAULT_CATEGORY_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        Mockito.when(categoryRepository.findByIdAndUserIdAndIsDeletedTrue(categoryId, userId))
                .thenReturn(Optional.of(category));
        Mockito.when(categoryRepository.existsByUserIdAndNameAndIsDeletedFalse(userId, category.getName()))
                .thenReturn(false);
        Mockito.when(categoryRepository.restoreCategoryById(categoryId, userId)).thenReturn(1);

        categoryService.restoreCategory(categoryId);

        Mockito.verify(categoryRepository).restoreCategoryById(categoryId, userId);
    }

    @Test
    void restoreCategoryRejectsDuplicateName() {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        var categoryId = CategoryDataFactory.DEFAULT_CATEGORY_ID;
        Category category = CategoryDataFactory.createDefaultCategory(userId);
        category.setDeleted(true);
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        Mockito.when(categoryRepository.findByIdAndUserIdAndIsDeletedTrue(categoryId, userId))
                .thenReturn(Optional.of(category));
        Mockito.when(categoryRepository.existsByUserIdAndNameAndIsDeletedFalse(userId, category.getName()))
                .thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> categoryService.restoreCategory(categoryId));
        Mockito.verify(categoryRepository, Mockito.never()).restoreCategoryById(categoryId, userId);
    }

    @Test
    void restoreCategoryRejectsCategoryOutsideCurrentUsersDeletedCategories() {
        var userId = UserInfoDataFactory.DEFAULT_USER_ID;
        var categoryId = CategoryDataFactory.DEFAULT_CATEGORY_ID;
        Mockito.when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        Mockito.when(categoryRepository.findByIdAndUserIdAndIsDeletedTrue(categoryId, userId))
                .thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.restoreCategory(categoryId));
    }
}
