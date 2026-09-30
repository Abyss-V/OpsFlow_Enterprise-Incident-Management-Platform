CREATE TABLE services
(
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    responsible_team_id UUID NOT NULL,
    created_at timestamp with time zone NOT NULL default current_timestamp,
    UNIQUE(workspace_id,name),
    CONSTRAINT fk_service_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE RESTRICT,
    CONSTRAINT fk_service_team FOREIGN KEY (responsible_team_id) REFERENCES teams(id) ON DELETE RESTRICT

);
