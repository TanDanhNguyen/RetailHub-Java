package com.retailhub.common.pagination;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageResultTest {

    @Test
    void shouldIdentifyFirstPage() {
        PageResult<String> result = new PageResult<>(
                List.of("A", "B"),
                0,
                10,
                25,
                3
        );

        assertTrue(result.first());
        assertFalse(result.last());
    }

    @Test
    void shouldIdentifyLastPage() {
        PageResult<String> result = new PageResult<>(
                List.of("A"),
                2,
                10,
                21,
                3
        );

        assertFalse(result.first());
        assertTrue(result.last());
    }

    @Test
    void shouldHandleEmptyResult() {
        PageResult<String> result = new PageResult<>(
                List.of(),
                0,
                10,
                0,
                0
        );

        assertTrue(result.first());
        assertTrue(result.last());
        assertTrue(result.content().isEmpty());
    }
}