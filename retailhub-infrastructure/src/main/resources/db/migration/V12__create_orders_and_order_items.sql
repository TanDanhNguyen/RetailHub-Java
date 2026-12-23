CREATE TABLE dbo.orders (
    id BIGINT IDENTITY(1,1) NOT NULL,
    order_number NVARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    status NVARCHAR(20) NOT NULL,
    total_amount DECIMAL(19, 4) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    notes NVARCHAR(1000) NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_orders PRIMARY KEY (id),
    CONSTRAINT UQ_orders_order_number UNIQUE (order_number),
    CONSTRAINT CK_orders_total_amount CHECK (total_amount >= 0),
    CONSTRAINT CK_orders_status CHECK (
        status IN (
            'DRAFT', 'PENDING', 'CONFIRMED',
            'PROCESSING', 'COMPLETED', 'CANCELLED'
        )
    )
);

CREATE INDEX IX_orders_customer_id
    ON dbo.orders(customer_id);

CREATE INDEX IX_orders_status
    ON dbo.orders(status);

CREATE INDEX IX_orders_created_at
    ON dbo.orders(created_at);


CREATE TABLE dbo.order_items (
    id BIGINT IDENTITY(1,1) NOT NULL,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku NVARCHAR(100) NOT NULL,
    product_name NVARCHAR(255) NOT NULL,
    unit_price DECIMAL(19, 4) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    quantity INT NOT NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_order_items PRIMARY KEY (id),
    CONSTRAINT FK_order_items_orders
        FOREIGN KEY (order_id) REFERENCES dbo.orders(id),
    CONSTRAINT FK_order_items_products
        FOREIGN KEY (product_id) REFERENCES dbo.products(id),
    CONSTRAINT CK_order_items_unit_price CHECK (unit_price >= 0),
    CONSTRAINT CK_order_items_quantity CHECK (quantity > 0)
);

CREATE INDEX IX_order_items_order_id
    ON dbo.order_items(order_id);

CREATE INDEX IX_order_items_product_id
    ON dbo.order_items(product_id);