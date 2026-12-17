package com.retailhub.domain.entity;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BaseEntityTest {

    @Test
    void shouldCreateEntityWithoutId() {
        TestEntity entity = new TestEntity();

        assertThat(entity.getId()).isNull();
        assertThat(entity.isPersisted()).isFalse();
    }

    @Test
    void shouldCreateEntityWithValidId() {
        TestEntity entity = new TestEntity(1L);

        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.isPersisted()).isTrue();
    }

    @Test
    void shouldRejectZeroId() {
        assertThatThrownBy(() -> new TestEntity(0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Entity ID must be greater than zero");
    }

    @Test
    void shouldRejectNegativeId() {
        assertThatThrownBy(() -> new TestEntity(-1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Entity ID must be greater than zero");
    }

    @Test
    void shouldReturnTrueWhenComparingSameEntity() {
        TestEntity entity = new TestEntity(1L);

        assertThat(entity.equals(entity)).isTrue();
    }

    @Test
    void shouldReturnTrueWhenTwoEntitiesHaveSameTypeAndId() {
        TestEntity first = new TestEntity(1L);
        TestEntity second = new TestEntity(1L);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void shouldReturnFalseWhenEntitiesHaveDifferentIds() {
        TestEntity first = new TestEntity(1L);
        TestEntity second = new TestEntity(2L);

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldReturnFalseWhenComparingEntitiesWithoutId() {
        TestEntity first = new TestEntity();
        TestEntity second = new TestEntity();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldReturnFalseWhenEntitiesHaveDifferentTypes() {
        TestEntity first = new TestEntity(1L);
        AnotherTestEntity second = new AnotherTestEntity(1L);

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldKeepHashCodeStableBeforeAndAfterIdAssignment() {
        TestEntity entity = new TestEntity();
        int initialHashCode = entity.hashCode();

        entity.assignId(1L);

        assertThat(entity.hashCode()).isEqualTo(initialHashCode);
    }

    private static class TestEntity extends BaseEntity {

        TestEntity() {
        }

        TestEntity(Long id) {
            super(id);
        }

        void assignId(Long id) {
            setId(id);
        }
    }

    private static class AnotherTestEntity extends BaseEntity {

        AnotherTestEntity(Long id) {
            super(id);
        }
    }
}
