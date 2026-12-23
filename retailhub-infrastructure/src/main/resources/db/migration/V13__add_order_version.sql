ALTER TABLE dbo.orders
ADD version BIGINT NOT NULL
    CONSTRAINT DF_orders_version DEFAULT 0;