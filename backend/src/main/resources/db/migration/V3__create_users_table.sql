CREATE TABLE users
(
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    UNIQUE (email),
    CONSTRAINT fk_user_workspace
        FOREIGN KEY (workspace_id)
        REFERENCES workspaces(id)
        ON DELETE RESTRICT
);
