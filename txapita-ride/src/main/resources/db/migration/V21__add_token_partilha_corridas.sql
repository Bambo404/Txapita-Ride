-- ============================================================
-- V21 - Token aleatório para partilha pública da rota
-- (substitui o uso do ID sequencial no link público)
-- ============================================================

ALTER TABLE corridas ADD COLUMN token_partilha VARCHAR(36);

UPDATE corridas SET token_partilha = gen_random_uuid()::text WHERE token_partilha IS NULL;

ALTER TABLE corridas ALTER COLUMN token_partilha SET NOT NULL;

CREATE UNIQUE INDEX idx_corridas_token_partilha ON corridas(token_partilha);
