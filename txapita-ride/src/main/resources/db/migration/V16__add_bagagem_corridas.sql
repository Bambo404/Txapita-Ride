-- ============================================================
-- V16 - Adicionar extra "bagagem" às corridas
-- ============================================================

ALTER TABLE corridas
    ADD COLUMN bagagem BOOLEAN NOT NULL DEFAULT FALSE;

COMMENT ON COLUMN corridas.bagagem IS 'Passageiro pediu extra de bagagem (+20 MT)';
