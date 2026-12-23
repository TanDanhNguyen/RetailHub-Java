-- =========================================================
-- V9: Warehouse, Inventory and Stock Movement
-- =========================================================

-- 1. Create warehouses
CREATE TABLE dbo.warehouses (
    id BIGINT IDENTITY(1,1) NOT NULL,
    code NVARCHAR(50) NOT NULL,
    name NVARCHAR(150) NOT NULL,
    address NVARCHAR(500) NULL,
    is_active BIT NOT NULL DEFAULT 1,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_warehouses PRIMARY KEY (id),
    CONSTRAINT UQ_warehouses_code UNIQUE (code),

    CONSTRAINT CK_warehouses_code_not_empty
        CHECK (LEN(LTRIM(RTRIM(code))) > 0),

    CONSTRAINT CK_warehouses_name_not_empty
        CHECK (LEN(LTRIM(RTRIM(name))) > 0)
);

-- 2. Create default warehouse
INSERT INTO dbo.warehouses (
    code,
    name,
    address,
    is_active,
    created_at
)
VALUES (
    N'MAIN',
    N'Main Warehouse',
    NULL,
    1,
    SYSDATETIMEOFFSET()
);

-- 3. Create inventories
CREATE TABLE dbo.inventories (
    id BIGINT IDENTITY(1,1) NOT NULL,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_inventories PRIMARY KEY (id),

    CONSTRAINT UQ_inventories_product_warehouse
        UNIQUE (product_id, warehouse_id),

    CONSTRAINT FK_inventories_products
        FOREIGN KEY (product_id)
        REFERENCES dbo.products(id),

    CONSTRAINT FK_inventories_warehouses
        FOREIGN KEY (warehouse_id)
        REFERENCES dbo.warehouses(id),

    CONSTRAINT CK_inventories_quantity
        CHECK (quantity >= 0),

    CONSTRAINT CK_inventories_version
        CHECK (version >= 0)
);

CREATE INDEX IX_inventories_warehouse_id
    ON dbo.inventories(warehouse_id);

-- 4. Migrate existing product stock to default warehouse
INSERT INTO dbo.inventories (
    product_id,
    warehouse_id,
    quantity,
    version,
    created_at
)
SELECT
    p.id,
    w.id,
    p.stock_quantity,
    0,
    SYSDATETIMEOFFSET()
FROM dbo.products p
CROSS JOIN dbo.warehouses w
WHERE w.code = N'MAIN';

-- 5. Create stock movements
CREATE TABLE dbo.stock_movements (
    id BIGINT IDENTITY(1,1) NOT NULL,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    movement_type NVARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    reason NVARCHAR(500) NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_stock_movements PRIMARY KEY (id),

    CONSTRAINT FK_stock_movements_products
        FOREIGN KEY (product_id)
        REFERENCES dbo.products(id),

    CONSTRAINT FK_stock_movements_warehouses
        FOREIGN KEY (warehouse_id)
        REFERENCES dbo.warehouses(id),

    CONSTRAINT CK_stock_movements_type
        CHECK (
            movement_type IN (
                N'INBOUND',
                N'OUTBOUND',
                N'ADJUSTMENT'
            )
        ),

    CONSTRAINT CK_stock_movements_quantity
        CHECK (quantity > 0)
);

CREATE INDEX IX_stock_movements_product_id
    ON dbo.stock_movements(product_id);

CREATE INDEX IX_stock_movements_warehouse_id
    ON dbo.stock_movements(warehouse_id);

CREATE INDEX IX_stock_movements_created_at
    ON dbo.stock_movements(created_at);