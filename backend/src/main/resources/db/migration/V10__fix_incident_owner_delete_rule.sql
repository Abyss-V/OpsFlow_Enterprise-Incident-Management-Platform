ALTER TABLE incidents
DROP CONSTRAINT incidents_owner_id_fkey;

ALTER TABLE incidents
    ADD CONSTRAINT incidents_owner_id_fkey
        FOREIGN KEY (owner_id)
            REFERENCES users(id)
            ON DELETE SET NULL;


ALTER TABLE users ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE services ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE workspaces ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE teams ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO  users(id,workspace_id,name,email,role,password) values('b41f2132-6e9e-4a82-b420-787625ab2030',null,'yassine','yassine@email.com','PLATFORMADMIN',crypt('qwertyuio', gen_salt('bf', 12)));