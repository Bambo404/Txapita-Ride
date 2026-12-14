-- ============================================================
-- V9 - Comentários de avaliações na tabela corridas
-- ============================================================

ALTER TABLE corridas
    ADD COLUMN comentario_passageiro VARCHAR(500),
    ADD COLUMN comentario_motorista  VARCHAR(500),
    ADD COLUMN avaliado_em_passageiro TIMESTAMP,
    ADD COLUMN avaliado_em_motorista  TIMESTAMP;

COMMENT ON COLUMN corridas.comentario_passageiro IS 'Comentário do passageiro ao avaliar o motorista';
COMMENT ON COLUMN corridas.comentario_motorista IS 'Comentário do motorista ao avaliar o passageiro';
COMMENT ON COLUMN corridas.avaliado_em_passageiro IS 'Quando o passageiro avaliou o motorista';
COMMENT ON COLUMN corridas.avaliado_em_motorista IS 'Quando o motorista avaliou o passageiro';
