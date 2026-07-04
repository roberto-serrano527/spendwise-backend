-- ====================================================
-- V2: Reminders & Credit Cards
-- ====================================================

-- Tarjetas de crédito del usuario
CREATE TABLE credit_cards (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    alias            VARCHAR(100) NOT NULL,
    last_four_digits VARCHAR(4),
    cut_off_day      SMALLINT NOT NULL CHECK (cut_off_day BETWEEN 1 AND 31),
    payment_due_day  SMALLINT NOT NULL CHECK (payment_due_day BETWEEN 1 AND 31),
    credit_limit     DECIMAL(12,2),
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_credit_cards_user ON credit_cards(user_id) WHERE is_active = TRUE;

-- ────────────────────────────────────────────────────

-- Recordatorios genéricos
CREATE TABLE reminders (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title            VARCHAR(200) NOT NULL,
    amount           DECIMAL(12,2),
    recurrence       VARCHAR(20) NOT NULL CHECK (recurrence IN ('ONCE', 'MONTHLY', 'WEEKLY')),
    remind_day       SMALLINT,
    remind_date      DATE,
    days_before      SMALLINT NOT NULL DEFAULT 1,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    last_sent_at     TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reminders_user ON reminders(user_id) WHERE is_active = TRUE;
