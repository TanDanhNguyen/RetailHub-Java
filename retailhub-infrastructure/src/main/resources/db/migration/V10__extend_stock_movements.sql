-- =========================================================
-- V10: Extend Stock Movements
-- =========================================================

-- 1. Add occurred_at
ALTER TABLE dbo.stock_movements
ADD occurred_at DATETIMEOFFSET(7) NULL;

-- 2. Backfill occurred_at
EXEC sp_executesql N'
    UPDATE dbo.stock_movements
    SET occurred_at = created_at
    WHERE occurred_at IS NULL;
';

-- 3. Make occurred_at NOT NULL
ALTER TABLE dbo.stock_movements
ALTER COLUMN occurred_at DATETIMEOFFSET(7) NOT NULL;

-- 4. Add quantity_after
EXEC sp_executesql N'
    ALTER TABLE dbo.stock_movements
    ADD quantity_after INT NOT NULL
        CONSTRAINT DF_stock_movements_quantity_after DEFAULT 0;
';

-- 5. Add quantity_after constraint
EXEC sp_executesql N'
    ALTER TABLE dbo.stock_movements
    ADD CONSTRAINT CK_stock_movements_quantity_after
    CHECK (quantity_after >= 0);
';

-- 6. Add occurred_at index
CREATE INDEX IX_stock_movements_occurred_at
    ON dbo.stock_movements(occurred_at);