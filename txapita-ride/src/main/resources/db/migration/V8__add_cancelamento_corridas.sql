-- ============================================================
-- V8 - Campos de cancelamento na tabela corridas
-- ============================================================

ALTER TABLE corridas
    ADD COLUMN motivo_cancelamento VARCHAR(255),
    ADD COLUMN taxa_cancelamento NUMERIC(10,2),
    ADD COLUMN taxa_pendente BOOLEAN DEFAULT FALSE,
    ADD COLUMN cancelado_em TIMESTAMP,
    ADD COLUMN cancelado_por VARCHAR(20);

COMMENT ON COLUMN corridas.motivo_cancelamento IS 'Motivo do cancelamento (texto livre ou código)';
COMMENT ON COLUMN corridas.taxa_cancelamento IS 'Valor da taxa (30 MT ou 0 se grátis)';
COMMENT ON COLUMN corridas.taxa_pendente IS 'TRUE se a taxa ainda não foi paga pelo passageiro';
COMMENT ON COLUMN corridas.cancelado_por IS 'PASSAGEIRO ou MOTORISTA';
