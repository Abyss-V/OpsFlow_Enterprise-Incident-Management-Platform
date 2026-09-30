CREATE TABLE teams
(
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    UNIQUE(workspace_id, name),
    CONSTRAINT fk_team_workspace
        FOREIGN KEY (workspace_id)
        REFERENCES workspaces(id)
        ON DELETE RESTRICT
);

ALTER TABLE users
    ADD COLUMN team_id UUID
    REFERENCES teams(id)
    ON DELETE RESTRICT;
