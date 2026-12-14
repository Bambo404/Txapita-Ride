-- ============================================================
-- V5 - Tabela de mensagens do chat dos motoristas
-- ============================================================

CREATE TABLE chat_mensagens (
    id              BIGSERIAL PRIMARY KEY,
    motorista_id    BIGINT       NOT NULL REFERENCES motoristas(id) ON DELETE CASCADE,
    sala            VARCHAR(50)  NOT NULL DEFAULT 'GERAL',
                    -- GERAL | TRANSITO | EMERGENCIA
    conteudo        TEXT,
    tipo            VARCHAR(20)  NOT NULL DEFAULT 'TEXTO',
                    -- TEXTO | AUDIO | LOCALIZACAO
    url_audio       VARCHAR(255),
    latitude        DOUBLE PRECISION,
    longitude       DOUBLE PRECISION,
    enviado_em      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_chat_sala_data ON chat_mensagens(sala, enviado_em DESC);
CREATE INDEX idx_chat_motorista  ON chat_mensagens(motorista_id);

COMMENT ON TABLE chat_mensagens IS 'Mensagens do chat entre motoristas do Txapita Ride';
