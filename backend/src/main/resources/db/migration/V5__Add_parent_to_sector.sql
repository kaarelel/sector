DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = 'sector' AND column_name = 'parent_id'
        ) THEN
            ALTER TABLE sector ADD COLUMN parent_id BIGINT;
        END IF;
    END $$;

DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1
            FROM pg_constraint c
                     JOIN pg_class t ON c.conrelid = t.oid
            WHERE c.conname = 'fk_sector_parent' AND t.relname = 'sector'
        ) THEN
            ALTER TABLE sector
                ADD CONSTRAINT fk_sector_parent
                    FOREIGN KEY (parent_id) REFERENCES sector(id) ON DELETE SET NULL;
        END IF;
    END $$;