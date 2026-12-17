CREATE TABLE dbo.auditing_test_entities
(
    id BIGINT IDENTITY(1,1) NOT NULL,
    name NVARCHAR(100) NOT NULL,

    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NULL,

    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_auditing_test_entities
        PRIMARY KEY (id)
);
