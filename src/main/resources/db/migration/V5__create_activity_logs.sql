CREATE TABLE activity_logs (
                               id BIGSERIAL PRIMARY KEY,
                               actor_email VARCHAR(150) NOT NULL,
                               action VARCHAR(50) NOT NULL,
                               entity_type VARCHAR(50),
                               entity_id VARCHAR(100),
                               details TEXT,
                               ip_address VARCHAR(64),
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_activity_logs_created_at ON activity_logs (created_at DESC);