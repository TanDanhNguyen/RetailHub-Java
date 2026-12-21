CREATE TABLE dbo.users (
    id BIGINT IDENTITY(1,1) NOT NULL,
    username NVARCHAR(50) NOT NULL,
    email NVARCHAR(255) NOT NULL,
    password_hash NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(150) NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_users PRIMARY KEY (id),
    CONSTRAINT UQ_users_username UNIQUE (username),
    CONSTRAINT UQ_users_email UNIQUE (email),

    CONSTRAINT CK_users_username_not_empty
        CHECK (LEN(LTRIM(RTRIM(username))) > 0),

    CONSTRAINT CK_users_email_not_empty
        CHECK (LEN(LTRIM(RTRIM(email))) > 0),

    CONSTRAINT CK_users_password_hash_not_empty
        CHECK (LEN(LTRIM(RTRIM(password_hash))) > 0),

    CONSTRAINT CK_users_full_name_not_empty
        CHECK (LEN(LTRIM(RTRIM(full_name))) > 0)
);

CREATE TABLE dbo.roles (
    id BIGINT IDENTITY(1,1) NOT NULL,
    name NVARCHAR(50) NOT NULL,
    description NVARCHAR(255) NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_roles PRIMARY KEY (id),
    CONSTRAINT UQ_roles_name UNIQUE (name),

    CONSTRAINT CK_roles_name_not_empty
        CHECK (LEN(LTRIM(RTRIM(name))) > 0)
);

CREATE TABLE dbo.user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    created_at DATETIMEOFFSET(7) NOT NULL,
    updated_at DATETIMEOFFSET(7) NULL,
    created_by NVARCHAR(100) NULL,
    updated_by NVARCHAR(100) NULL,

    CONSTRAINT PK_user_roles
        PRIMARY KEY (user_id, role_id),

    CONSTRAINT FK_user_roles_users
        FOREIGN KEY (user_id)
        REFERENCES dbo.users(id)
        ON DELETE CASCADE,

    CONSTRAINT FK_user_roles_roles
        FOREIGN KEY (role_id)
        REFERENCES dbo.roles(id)
        ON DELETE CASCADE
);

CREATE INDEX IX_user_roles_role_id
    ON dbo.user_roles(role_id);

-- Seed default roles
INSERT INTO dbo.roles (
    name,
    description,
    created_at
)
VALUES
    (
        N'ADMIN',
        N'System administrator',
        SYSDATETIMEOFFSET()
    ),
    (
        N'MANAGER',
        N'Store manager',
        SYSDATETIMEOFFSET()
    ),
    (
        N'STAFF',
        N'Store staff',
        SYSDATETIMEOFFSET()
    );