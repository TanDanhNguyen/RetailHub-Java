
package com.retailhub.infrastructure.persistence;

import com.retailhub.application.dto.query.category.CategorySearchCriteria;
import com.retailhub.application.port.output.repository.CategoryRepository;
import com.retailhub.common.pagination.PageRequest;
import com.retailhub.common.pagination.SortDirection;
import com.retailhub.domain.entity.Category;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Transactional
class CategoryRepositoryIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldSaveAndFindCategory() {
        // Arrange
        Category category = new Category(
                "Integration Test Category",
                "Category created by integration test"
        );

        // Act
        Category savedCategory = categoryRepository.save(category);

        // Assert
        assertThat(savedCategory.getId()).isNotNull();
        assertThat(savedCategory.getName())
                .isEqualTo("Integration Test Category");
        assertThat(savedCategory.getDescription())
                .isEqualTo("Category created by integration test");
        assertThat(savedCategory.isActive()).isTrue();

        // Verify database query
        Category foundCategory = categoryRepository
                .findById(savedCategory.getId())
                .orElseThrow();

        assertThat(foundCategory.getId())
                .isEqualTo(savedCategory.getId());
        assertThat(foundCategory.getName())
                .isEqualTo("Integration Test Category");
    }

    @Test
    void shouldFindCategoryByName() {
        // Arrange
        Category category = new Category(
                "Electronics Integration",
                "Electronics category"
        );

        Category savedCategory = categoryRepository.save(category);

        // Act
        var result = categoryRepository.findByName(
                "Electronics Integration"
        );

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId())
                .isEqualTo(savedCategory.getId());
    }

    @Test
    void shouldCheckWhetherCategoryExistsByName() {
        // Arrange
        Category category = new Category(
                "Furniture Integration",
                "Furniture category"
        );

        categoryRepository.save(category);

        // Act
        boolean exists = categoryRepository.existsByName(
                "Furniture Integration"
        );

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    void shouldFindAllActiveCategories() {
        // Arrange
        categoryRepository.save(
                new Category("Active Category Integration", null)
        );

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                PageRequest.defaultRequest(),
                true
        );

        // Act
        var result = categoryRepository.search(criteria);

        // Assert
        assertThat(result.content())
                .isNotEmpty()
                .allMatch(Category::isActive);
    }
    @Test
    void shouldFindAllCategories() {
        // Arrange
        categoryRepository.save(
                new Category("Category A Integration", null)
        );

        categoryRepository.save(
                new Category("Category B Integration", null)
        );

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                PageRequest.defaultRequest(),
                null
        );

        // Act
        var result = categoryRepository.search(criteria);

        // Assert
        assertThat(result.content()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(result.totalElements()).isGreaterThanOrEqualTo(2);
    }
    @Test
    void shouldFindAllInactiveCategories() {
        // Arrange
        Category category = categoryRepository.save(
                new Category("Inactive Category Integration", null)
        );

        category.deactivate();
        categoryRepository.save(category);

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                PageRequest.defaultRequest(),
                false
        );

        // Act
        var result = categoryRepository.search(criteria);

        // Assert
        assertThat(result.content())
                .isNotEmpty()
                .allMatch(categoryResult -> !categoryResult.isActive());
    }
    @Test
    void shouldReturnCategoriesWithPaginationAndSorting() {
        // Arrange
        categoryRepository.save(
                new Category("Pagination Category A", null)
        );

        categoryRepository.save(
                new Category("Pagination Category B", null)
        );

        categoryRepository.save(
                new Category("Pagination Category C", null)
        );

        CategorySearchCriteria criteria = new CategorySearchCriteria(
                new PageRequest(
                        0,
                        2,
                        "name",
                        SortDirection.ASC
                ),
                null
        );

        // Act
        var result = categoryRepository.search(criteria);

        // Assert
        assertThat(result.content()).hasSize(2);
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isGreaterThanOrEqualTo(3);
        assertThat(result.totalPages()).isGreaterThanOrEqualTo(2);

        assertThat(result.content())
                .extracting(Category::getName)
                .isSorted();
    }
}
