-- ============================================================
-- V11 - Suspensão por cancelamentos abusivos
-- ============================================================

ALTER TABLE motoristas
    ADD COLUMN cancelamentos_hoje INT NOT NULL DEFAULT 0,
    ADD COLUMN data_ultimo_reset_cancelamentos DATE DEFAULT CURRENT_DATE,
    ADD COLUMN suspenso_ate TIMESTAMP,
    ADD COLUMN motivo_suspensao VARCHAR(255);

COMMENT ON COLUMN motoristas.cancelamentos_hoje IS 'Cancelamentos injustificados feitos hoje';
COMMENT ON COLUMN motoristas.data_ultimo_reset_cancelamentos IS 'Data do último reset diário do contador';
COMMENT ON COLUMN motoristas.suspenso_ate IS 'Suspensão ativa até esta data/hora';
COMMENT ON COLUMN motoristas.motivo_suspensao IS 'Motivo da suspensão automática';
