CREATE TABLE incidents (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    version BIGINT NOT NULL DEFAULT 0
);
