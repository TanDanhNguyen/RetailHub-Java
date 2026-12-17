package com.retailhub.application.service;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.application.dto.request.category.CreateCategoryRequest;
import com.retailhub.application.dto.request.category.UpdateCategoryRequest;
import com.retailhub.application.dto.response.category.CategoryResponse;
import com.retailhub.application.exception.DuplicateResourceException;
import com.retailhub.application.exception.ResourceNotFoundException;
import com.retailhub.application.mapper.CategoryApplicationMapper;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryApplicationServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryApplicationMapper mapper;

    @InjectMocks
    private CategoryApplicationService service;

    @Test
    void shouldCreateCategorySuccessfully() {
        Category saved = new Category("Electronics", "Electronic devices");

        CategoryResponse expected = new CategoryResponse(
                1L, "Electronics", "Electronic devices", true
        );

        when(categoryRepository.existsByName("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(saved);

        when(mapper.toResponse(saved))
                .thenReturn(expected);

        assertThat(service.create(
                new CreateCategoryRequest("Electronics", "Electronic devices")
        )).isEqualTo(expected);
    }

    @Test
    void shouldRejectDuplicateCategoryName() {
        when(categoryRepository.existsByName("Electronics"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(
                new CreateCategoryRequest("Electronics", null)
        )).isInstanceOf(DuplicateResourceException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldUpdateCategorySuccessfully() {
        Category existing = Category.reconstitute(
                1L, "Old Name", "Old description", true
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(categoryRepository.existsByName("New Name"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toResponse(any(Category.class)))
                .thenReturn(new CategoryResponse(
                        1L, "New Name", "New description", true
                ));

        CategoryResponse result = service.update(
                1L,
                new UpdateCategoryRequest("New Name", "New description")
        );

        assertThat(result.name()).isEqualTo("New Name");
        verify(categoryRepository).save(existing);
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldDeactivateCategory() {
        Category category = Category.reconstitute(
                1L, "Electronics", null, true
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.deactivate(1L);

        assertThat(category.isActive()).isFalse();
        verify(categoryRepository).save(category);
    }

    @Test
    void shouldSearchCategoriesSuccessfully() {
        // Arrange
        Category category = Category.reconstitute(
                1L,
                "Electronics",
                "Electronic devices",
                true
        );

        CategoryResponse expected = new CategoryResponse(
                1L,
                "Electronics",
                "Electronic devices",
                true
        );

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                PageRequest.defaultRequest(),
                true
        );

        PageResult<Category> repositoryResult = new PageResult<>(
                List.of(category),
                0,
                10,
                1,
                1
        );

        when(categoryRepository.search(criteria))
                .thenReturn(repositoryResult);

        when(mapper.toResponse(category))
                .thenReturn(expected);

        // Act
        PageResult<CategoryResponse> result = service.search(criteria);

        // Assert
        assertThat(result.content())
                .containsExactly(expected);

        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);

        verify(categoryRepository).search(criteria);
        verify(mapper).toResponse(category);
    }
}