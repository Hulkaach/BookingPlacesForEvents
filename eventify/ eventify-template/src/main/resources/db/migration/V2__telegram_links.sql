CREATE TABLE telegram_links (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(10) UNIQUE NOT NULL,
    telegram_chat_id BIGINT,
    telegram_username VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    linked_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT check_code_length CHECK (LENGTH(code) >= 6)
);

CREATE INDEX idx_telegram_links_code ON telegram_links(code);
CREATE INDEX idx_telegram_links_user ON telegram_links(user_id);
CREATE INDEX idx_telegram_links_telegram_chat_id ON telegram_links(telegram_chat_id);
CREATE INDEX idx_telegram_links_active ON telegram_links(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_telegram_links_expires ON telegram_links(expires_at) WHERE is_active = TRUE;

-- Комментарии к таблице
COMMENT ON TABLE telegram_links IS 'Таблица для привязки Telegram аккаунтов пользователей';
COMMENT ON COLUMN telegram_links.code IS 'Уникальный код для привязки (отправляется пользователю)';
COMMENT ON COLUMN telegram_links.telegram_chat_id IS 'ID чата в Telegram (заполняется после привязки)';
COMMENT ON COLUMN telegram_links.telegram_username IS 'Имя пользователя в Telegram (опционально)';
COMMENT ON COLUMN telegram_links.expires_at IS 'Дата истечения срока действия кода';
COMMENT ON COLUMN telegram_links.linked_at IS 'Дата и время привязки Telegram';
COMMENT ON COLUMN telegram_links.is_active IS 'Активна ли ссылка (становится false после привязки или истечения срока)';