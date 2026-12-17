package com.retailhub.common.pagination;

import org.testng.annotations.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageRequestTest {

    @Test
    void shouldCreateDefaultRequest() {
        PageRequest request = PageRequest.defaultRequest();

        assertEquals(0, request.page());
        assertEquals(10, request.size());
        assertEquals("createdAt", request.sortBy());
        assertEquals(SortDirection.DESC, request.sortDirection());
    }

    @Test
    void shouldCreateValidRequest() {
        PageRequest request = new PageRequest(
                1,
                20,
                "name",
                SortDirection.ASC
        );

        assertEquals(1, request.page());
        assertEquals(20, request.size());
        assertEquals("name", request.sortBy());
        assertEquals(SortDirection.ASC, request.sortDirection());
    }

    @Test
    void shouldRejectNegativePage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PageRequest(
                        -1, 10, "name", SortDirection.ASC
                )
        );
    }

    @Test
    void shouldRejectInvalidPageSize() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PageRequest(
                        0, 101, "name", SortDirection.ASC
                )
        );
    }

    @Test
    void shouldRejectZeroPageSize() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PageRequest(
                        0, 0, "name", SortDirection.ASC
                )
        );
    }

    @Test
    void shouldRejectBlankSortField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PageRequest(
                        0, 10, " ", SortDirection.ASC
                )
        );
    }

    @Test
    void shouldRejectNullSortDirection() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PageRequest(
                        0, 10, "name", null
                )
        );
    }
}