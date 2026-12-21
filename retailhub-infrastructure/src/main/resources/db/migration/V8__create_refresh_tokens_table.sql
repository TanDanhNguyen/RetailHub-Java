
CREATE TABLE dbo.refresh_tokens (
    id BIGINT IDENTITY(1,1) NOT NULL,
    user_id BIGINT NOT NULL,
    family_id UNIQUEIDENTIFIER NOT NULL,
    token_hash NVARCHAR(255) NOT NULL,
    expires_at DATETIMEOFFSET(7) NOT NULL,
    revoked_at DATETIMEOFFSET(7) NULL,
    replaced_by_token_hash NVARCHAR(255) NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_refresh_tokens PRIMARY KEY (id),

    CONSTRAINT FK_refresh_tokens_users
        FOREIGN KEY (user_id)
        REFERENCES dbo.users(id)
        ON DELETE CASCADE,

    CONSTRAINT UQ_refresh_tokens_token_hash
        UNIQUE (token_hash),

    CONSTRAINT CK_refresh_tokens_token_hash_not_empty
        CHECK (LEN(LTRIM(RTRIM(token_hash))) > 0),

    CONSTRAINT CK_refresh_tokens_replaced_by_not_empty
        CHECK (
            replaced_by_token_hash IS NULL
            OR LEN(LTRIM(RTRIM(replaced_by_token_hash))) > 0
        )
);

CREATE INDEX IX_refresh_tokens_family_id
    ON dbo.refresh_tokens(family_id);

CREATE INDEX IX_refresh_tokens_user_id
    ON dbo.refresh_tokens(user_id);
