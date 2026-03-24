CREATE DATABASE IF NOT EXISTS event_agent;
USE event_agent;

-- =========================================
-- 1. user
-- =========================================
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NULL,
    user_type VARCHAR(50) NOT NULL DEFAULT 'customer',
    status VARCHAR(50) NOT NULL DEFAULT 'active',
    location VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =========================================
-- 2. event_type
-- =========================================
CREATE TABLE event_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- =========================================
-- 3. business_type
-- =========================================
CREATE TABLE business_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- =========================================
-- 4. event_type_business_type
-- =========================================
CREATE TABLE event_type_business_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type_id BIGINT NOT NULL,
    business_type_id BIGINT NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    priority_weight INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_type_id) REFERENCES event_type(id),
    FOREIGN KEY (business_type_id) REFERENCES business_type(id),

    UNIQUE (event_type_id, business_type_id)
);

-- =========================================
-- 5. event
-- =========================================
CREATE TABLE event (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    event_type_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    budget DECIMAL(12,2),
    guest_count INT,
    event_date DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'draft',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (event_type_id) REFERENCES event_type(id)
);

-- =========================================
-- 6. event_metadata (KV)
-- =========================================
CREATE TABLE event_metadata (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    `key` VARCHAR(100) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id) REFERENCES event(id)
);

-- =========================================
-- 7. event_requirement
-- =========================================
CREATE TABLE event_requirement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    business_type_id BIGINT NOT NULL,
    title VARCHAR(255),
    budget_allocated DECIMAL(12,2),
    status VARCHAR(50) NOT NULL DEFAULT 'open',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id) REFERENCES event(id),
    FOREIGN KEY (business_type_id) REFERENCES business_type(id)
);

-- =========================================
-- 8. event_requirement_metadata (KV)
-- =========================================
CREATE TABLE event_requirement_metadata (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_requirement_id BIGINT NOT NULL,
    `key` VARCHAR(100) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_requirement_id) REFERENCES event_requirement(id)
);

-- =========================================
-- 9. business
-- =========================================
CREATE TABLE business (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_type_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    location VARCHAR(255),
    rating DECIMAL(3,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (business_type_id) REFERENCES business_type(id)
);

-- =========================================
-- 10. business_metadata (KV)
-- =========================================
CREATE TABLE business_metadata (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    `key` VARCHAR(100) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (business_id) REFERENCES business(id)
);

-- =========================================
-- 11. business_member
-- =========================================
CREATE TABLE business_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'owner',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (business_id) REFERENCES business(id),
    FOREIGN KEY (user_id) REFERENCES user(id),

    UNIQUE (business_id, user_id)
);

-- =========================================
-- 12. business_pricing
-- =========================================
CREATE TABLE business_pricing (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_id BIGINT NOT NULL,
    pricing_model VARCHAR(50) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    base_price DECIMAL(12,2),
    price_per_unit DECIMAL(12,2),
    min_price DECIMAL(12,2),
    max_price DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (business_id) REFERENCES business(id)
);

-- =========================================
-- 13. business_pricing_metadata (KV)
-- =========================================
CREATE TABLE business_pricing_metadata (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_pricing_id BIGINT NOT NULL,
    `key` VARCHAR(100) NOT NULL,
    value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (business_pricing_id) REFERENCES business_pricing(id)
);

-- =========================================
-- 14. match_result
-- =========================================
CREATE TABLE match_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    event_requirement_id BIGINT NOT NULL,
    business_id BIGINT NOT NULL,
    match_score DECIMAL(5,2),
    estimated_price DECIMAL(12,2),
    reasoning TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'suggested',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id) REFERENCES event(id),
    FOREIGN KEY (event_requirement_id) REFERENCES event_requirement(id),
    FOREIGN KEY (business_id) REFERENCES business(id)
);

-- =========================================
-- 15. lead
-- =========================================
CREATE TABLE lead (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    event_requirement_id BIGINT NULL,
    business_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'sent',
    message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id) REFERENCES event(id),
    FOREIGN KEY (event_requirement_id) REFERENCES event_requirement(id),
    FOREIGN KEY (business_id) REFERENCES business(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- =========================================
-- INDEXES
-- =========================================
CREATE INDEX idx_event_user_id ON event(user_id);
CREATE INDEX idx_event_type_id ON event(event_type_id);
CREATE INDEX idx_event_location ON event(location);

CREATE INDEX idx_event_metadata_event_id ON event_metadata(event_id);
CREATE INDEX idx_event_metadata_key ON event_metadata(`key`);

CREATE INDEX idx_event_requirement_event_id ON event_requirement(event_id);
CREATE INDEX idx_event_requirement_type_id ON event_requirement(business_type_id);

CREATE INDEX idx_event_requirement_metadata_req_id ON event_requirement_metadata(event_requirement_id);
CREATE INDEX idx_event_requirement_metadata_key ON event_requirement_metadata(`key`);

CREATE INDEX idx_business_type_id ON business(business_type_id);
CREATE INDEX idx_business_location ON business(location);

CREATE INDEX idx_business_metadata_business_id ON business_metadata(business_id);
CREATE INDEX idx_business_metadata_key ON business_metadata(`key`);

CREATE INDEX idx_business_pricing_business_id ON business_pricing(business_id);

CREATE INDEX idx_match_event_id ON match_result(event_id);
CREATE INDEX idx_match_requirement_id ON match_result(event_requirement_id);

CREATE INDEX idx_lead_event_id ON lead(event_id);
CREATE INDEX idx_lead_business_id ON lead(business_id);
CREATE INDEX idx_lead_user_id ON lead(user_id);