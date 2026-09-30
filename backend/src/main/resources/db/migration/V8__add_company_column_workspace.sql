ALTER TABLE workspaces ADD COLUMN country VARCHAR(255) NOT NULL;
ALTER TABLE workspaces ADD COLUMN company_email VARCHAR(255) NOT NULL UNIQUE;
ALTER TABLE workspaces ADD CONSTRAINT workspaces_name_unique UNIQUE (name);
ALTER TABLE services ADD CONSTRAINT uq_services_responsible_team UNIQUE (responsible_team_id);
ALTER TABLE workspaces ADD COLUMN company_name VARCHAR(255) NOT NULL UNIQUE;

