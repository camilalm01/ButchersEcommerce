CREATE TABLE audit_logs(

    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    event VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);