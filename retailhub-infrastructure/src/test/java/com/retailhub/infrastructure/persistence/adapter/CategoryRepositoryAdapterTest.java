
package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.PageResult;
import com.retailhub.domain.entity.Category;
import com.retailhub.infrastructure.persistence.entity.CategoryJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.CategoryMapper;
import com.retailhub.infrastructure.persistence.repository.CategoryJpaRepository;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CategoryRepositoryAdapterTest {

    private CategoryJpaRepository jpaRepository;
    private CategoryMapper mapper;
    private CategoryRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaRepository = mock(CategoryJpaRepository.class);
        mapper = mock(CategoryMapper.class);

        adapter = new CategoryRepositoryAdapter(
                jpaRepository,
                mapper
        );
    }

    @Test
    void shouldSaveNewCategory() {
        Category category =
                new Category("Electronics", "Electronic devices");

        CategoryJpaEntity entity =
                new CategoryJpaEntity(
                        "Electronics",
                        "Electronic devices",
                        true
                );

        Category savedCategory =
                Category.reconstitute(
                        1L,
                        "Electronics",
                        "Electronic devices",
                        true
                );

        when(mapper.toJpaEntity(category)).thenReturn(entity);
        when(jpaRepository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(savedCategory);

        Category result = adapter.save(category);

        assertThat(result).isSameAs(savedCategory);

        verify(mapper).toJpaEntity(category);
        verify(jpaRepository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void shouldUpdateExistingCategory() {
        Category category =
                Category.reconstitute(
                        1L,
                        "Computers",
                        "Computer products",
                        true
                );

        CategoryJpaEntity entity =
                new CategoryJpaEntity(
                        "Old name",
                        "Old description",
                        false
                );

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(jpaRepository.save(entity)).thenReturn(entity);

        when(mapper.toDomain(entity)).thenReturn(category);

        Category result = adapter.save(category);

        assertThat(result).isSameAs(category);

        verify(jpaRepository).findById(1L);
        verify(mapper).updateJpaEntity(category, entity);
        verify(jpaRepository).save(entity);
    }

    @Test
    void shouldThrowWhenUpdatingNonExistingCategory() {
        Category category =
                Category.reconstitute(
                        99L,
                        "Electronics",
                        null,
                        true
                );

        when(jpaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.save(category))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Category not found: 99");

        verify(jpaRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullCategory() {
        assertThatThrownBy(() -> adapter.save(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category must not be null");

        verifyNoInteractions(jpaRepository, mapper);
    }

    @Test
    void shouldFindCategoryById() {
        CategoryJpaEntity entity =
                new CategoryJpaEntity("Electronics", null, true);

        Category category =
                Category.reconstitute(
                        1L,
                        "Electronics",
                        null,
                        true
                );

        when(jpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(category);

        Optional<Category> result = adapter.findById(1L);

        assertThat(result).contains(category);
    }

    @Test
    void shouldReturnEmptyWhenCategoryDoesNotExist() {
        when(jpaRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Category> result = adapter.findById(99L);

        assertThat(result).isEmpty();

        verifyNoInteractions(mapper);
    }
}
