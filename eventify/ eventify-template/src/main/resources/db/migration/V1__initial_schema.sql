CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE events (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    date_time TIMESTAMP NOT NULL,
    total_tickets INTEGER NOT NULL,
    available_tickets INTEGER NOT NULL,
    cover_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_tickets_positive CHECK (total_tickets > 0 AND available_tickets >= 0),
    CONSTRAINT check_available_not_exceed_total CHECK (available_tickets <= total_tickets)
);

CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    event_id BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    ticket_count INTEGER NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiry_time TIMESTAMP,
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    timezone VARCHAR(50) DEFAULT 'UTC',
    CONSTRAINT check_ticket_count_positive CHECK (ticket_count > 0)
);

CREATE TABLE notification_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    notify_new_events BOOLEAN DEFAULT TRUE,
    notify_upcoming BOOLEAN DEFAULT TRUE,
    notify_before_hours INTEGER DEFAULT 24 CHECK (notify_before_hours BETWEEN 1 AND 24),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_events_date_time ON events(date_time);
CREATE INDEX idx_events_available_tickets ON events(available_tickets) WHERE available_tickets > 0;
CREATE INDEX idx_bookings_user ON bookings(user_id);
CREATE INDEX idx_bookings_event ON bookings(event_id);
CREATE INDEX idx_bookings_confirmed ON bookings(confirmed) WHERE NOT confirmed;
CREATE INDEX idx_bookings_expiry ON bookings(expiry_time) WHERE expiry_time IS NOT NULL;
CREATE INDEX idx_notification_preferences_user ON notification_preferences(user_id);

-- Тестовый администратор (пароль: admin123)
INSERT INTO users (email, password, role)
VALUES ('admin@example.com', '$2a$10$84SZMljXr1MD8WmM1i8kdeEIgd9IyAUJSFNH49inRZxt20jEWdLSq', 'ADMIN')
ON CONFLICT (email) DO NOTHING;

-- Тестовый пользователь (пароль: user123)
INSERT INTO users (email, password, role)
VALUES ('user@example.com', '$2a$10$ChLqI3fajnQUD4bHwueYv.fsxhoCGQ55u2yHJnRGPPFTtRPNxX59S', 'USER')
ON CONFLICT (email) DO NOTHING;