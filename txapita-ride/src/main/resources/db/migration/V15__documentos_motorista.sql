-- ============================================================
-- V15 - Documentos do motorista (fotos a submeter no app)
-- ============================================================

ALTER TABLE motoristas
    ADD COLUMN foto_bi VARCHAR(255),
    ADD COLUMN foto_carta VARCHAR(255),
    ADD COLUMN foto_livrete VARCHAR(255),
    ADD COLUMN foto_veiculo VARCHAR(255),
    ADD COLUMN foto_selfie_bi VARCHAR(255),
    ADD COLUMN documentos_submetidos_em TIMESTAMP,
    ADD COLUMN documentos_completos BOOLEAN NOT NULL DEFAULT FALSE;

COMMENT ON COLUMN motoristas.foto_bi IS 'URL da foto do BI';
COMMENT ON COLUMN motoristas.foto_carta IS 'URL da foto da carta de condução';
COMMENT ON COLUMN motoristas.foto_livrete IS 'URL da foto do livrete do veículo';
COMMENT ON COLUMN motoristas.foto_veiculo IS 'URL da foto do veículo com matrícula visível';
COMMENT ON COLUMN motoristas.foto_selfie_bi IS 'URL da selfie do motorista com o BI';
COMMENT ON COLUMN motoristas.documentos_completos IS 'TRUE quando todos os 5 documentos estão submetidos';
