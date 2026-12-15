-- ============================================================
-- V22 - Avisos do admin para motoristas (ex.: inspeção da viatura)
-- ============================================================

CREATE TABLE avisos_motorista (
    id              BIGSERIAL PRIMARY KEY,
    motorista_id    BIGINT       NOT NULL REFERENCES motoristas(id) ON DELETE CASCADE,
    admin_id        BIGINT       REFERENCES admins(id) ON DELETE SET NULL,
    tipo            VARCHAR(20)  NOT NULL DEFAULT 'INFORMACAO',
                    -- INFORMACAO | INSPECAO | DOCUMENTOS | PAGAMENTO | ADVERTENCIA
    titulo          VARCHAR(120) NOT NULL,
    mensagem        TEXT         NOT NULL,
    data_agendada   TIMESTAMP,
    local           VARCHAR(255),
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ENVIADO',
                    -- ENVIADO | LIDO | CONFIRMADO | RESPONDIDO
    resposta        TEXT,
    lido_em         TIMESTAMP,
    respondido_em   TIMESTAMP,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_avisos_motorista ON avisos_motorista(motorista_id, criado_em DESC);
