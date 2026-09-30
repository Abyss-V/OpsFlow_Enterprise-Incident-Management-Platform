CREATE TABLE workspaces(
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp
);
