CREATE TABLE flyway_migration_check
(
    id BIGINT IDENTITY(1,1) NOT NULL,
    description NVARCHAR(100) NOT NULL,
    created_at DATETIME2 NOT NULL
        CONSTRAINT DF_flyway_migration_check_created_at
        DEFAULT SYSUTCDATETIME(),

    CONSTRAINT PK_flyway_migration_check
        PRIMARY KEY (id)
);