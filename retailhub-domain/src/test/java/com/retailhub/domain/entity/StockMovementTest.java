package com.retailhub.domain.entity;

import com.retailhub.domain.enums.StockMovementType;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class StockMovementTest {

    @Test
    void shouldCreateInboundMovement() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.IN,
                100, 100, "Purchase order"
        );

        assertNull(movement.getId());
        assertEquals(1L, movement.getProductId());
        assertEquals(1L, movement.getWarehouseId());
        assertEquals(StockMovementType.IN, movement.getType());
        assertEquals(100, movement.getQuantityChange());
        assertEquals(100, movement.getQuantityAfter());
        assertEquals("Purchase order", movement.getReason());
        assertNotNull(movement.getOccurredAt());
    }

    @Test
    void shouldCreateOutboundMovement() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.OUT,
                -20, 80, "Customer order"
        );

        assertEquals(StockMovementType.OUT, movement.getType());
        assertEquals(-20, movement.getQuantityChange());
        assertEquals(80, movement.getQuantityAfter());
    }

    @Test
    void shouldCreatePositiveAdjustmentMovement() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.ADJUSTMENT,
                10, 110, "Stock count"
        );

        assertEquals(10, movement.getQuantityChange());
    }

    @Test
    void shouldCreateNegativeAdjustmentMovement() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.ADJUSTMENT,
                -5, 95, "Damaged goods"
        );

        assertEquals(-5, movement.getQuantityChange());
    }

    @Test
    void shouldNormalizeReason() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.IN,
                10, 10, "  Purchase order  "
        );

        assertEquals("Purchase order", movement.getReason());
    }

    @Test
    void shouldNormalizeBlankReasonToNull() {
        StockMovement movement = StockMovement.create(
                1L, 1L, StockMovementType.IN,
                10, 10, "   "
        );

        assertNull(movement.getReason());
    }

    @Test
    void shouldReconstitutePersistedMovement() {
        Instant occurredAt = Instant.parse("2026-12-22T08:00:00Z");

        StockMovement movement = StockMovement.reconstitute(
                10L, 1L, 2L,
                StockMovementType.OUT,
                -5, 15, "Order fulfillment",
                occurredAt
        );

        assertEquals(10L, movement.getId());
        assertEquals(1L, movement.getProductId());
        assertEquals(2L, movement.getWarehouseId());
        assertEquals(StockMovementType.OUT, movement.getType());
        assertEquals(-5, movement.getQuantityChange());
        assertEquals(15, movement.getQuantityAfter());
        assertEquals(occurredAt, movement.getOccurredAt());
        assertTrue(movement.isPersisted());
    }

    @Test
    void shouldRejectInvalidProductId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        0L, 1L, StockMovementType.IN,
                        10, 10, null
                )
        );
    }

    @Test
    void shouldRejectInvalidWarehouseId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, null, StockMovementType.IN,
                        10, 10, null
                )
        );
    }

    @Test
    void shouldRejectNullMovementType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, 1L, null,
                        10, 10, null
                )
        );
    }

    @Test
    void shouldRejectZeroQuantityChange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, 1L, StockMovementType.IN,
                        0, 10, null
                )
        );
    }

    @Test
    void shouldRejectNegativeInboundQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, 1L, StockMovementType.IN,
                        -10, 0, null
                )
        );
    }

    @Test
    void shouldRejectPositiveOutboundQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, 1L, StockMovementType.OUT,
                        10, 20, null
                )
        );
    }

    @Test
    void shouldRejectNegativeQuantityAfter() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.create(
                        1L, 1L, StockMovementType.OUT,
                        -10, -1, null
                )
        );
    }

    @Test
    void shouldRejectInvalidPersistedId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.reconstitute(
                        null, 1L, 1L,
                        StockMovementType.IN,
                        10, 10, null,
                        Instant.now()
                )
        );
    }

    @Test
    void shouldRejectNullOccurredAt() {
        assertThrows(
                IllegalArgumentException.class,
                () -> StockMovement.reconstitute(
                        1L, 1L, 1L,
                        StockMovementType.IN,
                        10, 10, null, null
                )
        );
    }
}