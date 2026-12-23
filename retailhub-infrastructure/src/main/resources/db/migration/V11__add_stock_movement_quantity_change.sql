-- =========================================================
-- V11: Add signed quantity change to stock movements
-- =========================================================

-- 1. Add nullable column in a separate batch
EXEC(N'
    ALTER TABLE dbo.stock_movements
    ADD quantity_change INT NULL;
');

-- 2. Backfill in a separate batch
EXEC(N'
    UPDATE dbo.stock_movements
    SET quantity_change =
        CASE
            WHEN movement_type = N''OUTBOUND'' THEN -quantity
            ELSE quantity
        END
    WHERE quantity_change IS NULL;
');

-- 3. Make column NOT NULL in a separate batch
EXEC(N'
    ALTER TABLE dbo.stock_movements
    ALTER COLUMN quantity_change INT NOT NULL;
');

-- 4. Add constraint in a separate batch
EXEC(N'
    ALTER TABLE dbo.stock_movements
    ADD CONSTRAINT CK_stock_movements_quantity_change
    CHECK (quantity_change <> 0);
');