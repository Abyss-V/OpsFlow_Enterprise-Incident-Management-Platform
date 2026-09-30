ALTER TABLE incidents
DROP CONSTRAINT incidents_owner_id_fkey;

ALTER TABLE incidents
    ADD CONSTRAINT incidents_owner_id_fkey
        FOREIGN KEY (owner_id)
            REFERENCES users(id)
            ON DELETE SET NULL;