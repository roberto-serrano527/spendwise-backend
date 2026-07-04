-- ====================================================
-- V1: SpendWise Core Schema
-- ====================================================

-- Tabla de usuarios (autenticación propia)
CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    currency      VARCHAR(3)  NOT NULL DEFAULT 'USD',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_active     BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_users_email ON users(email);

-- ────────────────────────────────────────────────────

-- Vinculación con Telegram (relación 1:1 opcional)
CREATE TABLE telegram_users (
    id           UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID    NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    telegram_id  BIGINT  NOT NULL UNIQUE,
    username     VARCHAR(100),
    linked_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_telegram_users_telegram_id ON telegram_users(telegram_id);

-- ────────────────────────────────────────────────────

-- Categorías (sistema + personalizadas por usuario)
CREATE TABLE categories (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        REFERENCES users(id) ON DELETE CASCADE,
    name       VARCHAR(100) NOT NULL,
    icon       VARCHAR(50),
    color      VARCHAR(7),
    is_system  BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed de categorías del sistema
INSERT INTO categories (name, icon, color, is_system) VALUES
    ('Alimentación',    '🍔', '#FF6B6B', TRUE),
    ('Transporte',      '🚗', '#4ECDC4', TRUE),
    ('Entretenimiento', '🎬', '#45B7D1', TRUE),
    ('Salud',           '💊', '#96CEB4', TRUE),
    ('Educación',       '📚', '#FFEAA7', TRUE),
    ('Hogar',           '🏠', '#DDA0DD', TRUE),
    ('Ropa',            '👕', '#98D8C8', TRUE),
    ('Otros',           '📦', '#B0C4DE', TRUE);

-- ────────────────────────────────────────────────────

-- Gastos (tabla principal)
CREATE TABLE expenses (
    id             UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id    UUID           REFERENCES categories(id) ON DELETE SET NULL,
    amount         DECIMAL(12, 2) NOT NULL CHECK (amount > 0),
    description    VARCHAR(500),
    expense_date   DATE           NOT NULL DEFAULT CURRENT_DATE,
    source         VARCHAR(20)    NOT NULL DEFAULT 'WEB'
                                  CHECK (source IN ('WEB', 'TELEGRAM', 'API')),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    deleted_at     TIMESTAMPTZ
);

-- Índices críticos para performance del dashboard
CREATE INDEX idx_expenses_user_date
    ON expenses(user_id, expense_date DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_expenses_user_category
    ON expenses(user_id, category_id)
    WHERE deleted_at IS NULL;

-- ────────────────────────────────────────────────────

-- Función para actualizar updated_at automáticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_expenses_updated_at
    BEFORE UPDATE ON expenses
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
