
CREATE TABLE dbo.categories (
    id BIGINT IDENTITY(1,1) NOT NULL,
    name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    is_active BIT NOT NULL DEFAULT 1,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_categories PRIMARY KEY (id),
    CONSTRAINT UQ_categories_name UNIQUE (name),

    CONSTRAINT CK_categories_name_not_empty
        CHECK (LEN(LTRIM(RTRIM(name))) > 0)
);

CREATE TABLE dbo.products (
    id BIGINT IDENTITY(1,1) NOT NULL,
    category_id BIGINT NOT NULL,
    sku NVARCHAR(50) NOT NULL,
    name NVARCHAR(200) NOT NULL,
    description NVARCHAR(1000) NULL,
    price DECIMAL(19,4) NOT NULL,
    currency_code NVARCHAR(3) NOT NULL,
    stock_quantity INT NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_products PRIMARY KEY (id),
    CONSTRAINT UQ_products_sku UNIQUE (sku),

    CONSTRAINT FK_products_categories
        FOREIGN KEY (category_id)
        REFERENCES dbo.categories(id),

    CONSTRAINT CK_products_price
        CHECK (price > 0),

    CONSTRAINT CK_products_stock_quantity
        CHECK (stock_quantity >= 0),

    CONSTRAINT CK_products_sku_not_empty
        CHECK (LEN(LTRIM(RTRIM(sku))) > 0)
);

CREATE INDEX IX_products_category_id
    ON dbo.products(category_id);

CREATE INDEX IX_products_is_active
    ON dbo.products(is_active);
