ALTER TABLE dbo.auditing_test_entities
ALTER COLUMN created_at DATETIMEOFFSET(7) NOT NULL;

ALTER TABLE dbo.auditing_test_entities
ALTER COLUMN updated_at DATETIMEOFFSET(7) NULL;