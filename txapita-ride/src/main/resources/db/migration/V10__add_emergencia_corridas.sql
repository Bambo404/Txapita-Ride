-- ============================================================
-- V10 - Campos de emergência (botão de pânico) na tabela corridas
-- ============================================================

ALTER TABLE corridas
    ADD COLUMN emergencia_acionada_em TIMESTAMP,
    ADD COLUMN emergencia_acionada_por VARCHAR(20),   -- PASSAGEIRO | MOTORISTA
    ADD COLUMN emergencia_lat DOUBLE PRECISION,
    ADD COLUMN emergencia_lng DOUBLE PRECISION,
    ADD COLUMN audio_emergencia_url VARCHAR(500),
    ADD COLUMN emergencia_resolvida BOOLEAN DEFAULT FALSE,
    ADD COLUMN emergencia_resolvida_em TIMESTAMP,
    ADD COLUMN emergencia_observacao VARCHAR(500);

COMMENT ON COLUMN corridas.emergencia_acionada_por IS 'Quem acionou o botão de pânico';
COMMENT ON COLUMN corridas.emergencia_lat IS 'Coordenada de latitude no momento do acionamento';
COMMENT ON COLUMN corridas.emergencia_lng IS 'Coordenada de longitude no momento do acionamento';
COMMENT ON COLUMN corridas.audio_emergencia_url IS 'URL da gravação de áudio ambiente (feita pela app)';
