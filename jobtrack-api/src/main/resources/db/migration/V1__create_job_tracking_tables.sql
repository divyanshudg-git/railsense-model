CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE job_applications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    company VARCHAR(160) NOT NULL,
    role_title VARCHAR(160) NOT NULL,
    status VARCHAR(24) NOT NULL,
    job_url VARCHAR(2048),
    notes VARCHAR(4000),
    applied_at DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_applications_user_applied_at
    ON job_applications(user_id, applied_at DESC, id);
CREATE INDEX idx_job_applications_user_status
    ON job_applications(user_id, status);
