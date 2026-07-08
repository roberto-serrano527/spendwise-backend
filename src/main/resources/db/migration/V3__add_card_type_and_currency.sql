-- ====================================================
-- V3: Add card type and set default currency to MXN
-- ====================================================

-- 1. Añadir columna card_type a credit_cards
ALTER TABLE credit_cards ADD COLUMN card_type VARCHAR(20) NOT NULL DEFAULT 'CREDIT';
ALTER TABLE credit_cards ADD CONSTRAINT chk_card_type CHECK (card_type IN ('CREDIT', 'DEBIT'));

-- 2. Cambiar moneda por defecto en la tabla users
ALTER TABLE users ALTER COLUMN currency SET DEFAULT 'MXN';

-- 3. Actualizar usuarios existentes que tuvieran USD a MXN (para la consistencia del pedido)
UPDATE users SET currency = 'MXN' WHERE currency = 'USD';
