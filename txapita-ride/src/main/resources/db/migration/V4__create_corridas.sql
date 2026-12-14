-- ============================================================
-- V4 - Tabela de Corridas
-- ============================================================

CREATE TABLE corridas (
    id                  BIGSERIAL PRIMARY KEY,
    passageiro_id       BIGINT          NOT NULL REFERENCES passageiros(id),
    motorista_id        BIGINT          REFERENCES motoristas(id),

    -- Localização
    origem              GEOMETRY(Point, 4326) NOT NULL,
    destino             GEOMETRY(Point, 4326) NOT NULL,
    origem_endereco     VARCHAR(255),
    destino_endereco    VARCHAR(255),

    -- Valores
    valor_oferecido     NUMERIC(10,2)   NOT NULL,
    valor_final         NUMERIC(10,2),
    modo_urgente        BOOLEAN         NOT NULL DEFAULT FALSE,

    -- Estado
    status              VARCHAR(30)     NOT NULL DEFAULT 'PENDENTE',
                        -- PENDENTE | ACEITA | EM_ANDAMENTO | CONCLUIDA
                        -- CANCELADA_PASSAGEIRO | CANCELADA_MOTORISTA
                        -- EMERGENCIA_CRITICA

    -- Segurança
    pin_validacao       VARCHAR(4),

    -- Timestamps
    criado_em           TIMESTAMP       NOT NULL DEFAULT NOW(),
    aceito_em           TIMESTAMP,
    inicio_em           TIMESTAMP,
    fim_em              TIMESTAMP,

    -- Avaliações
    avaliacao_passageiro INT,  -- 1 a 5 (passageiro avaliou o motorista)
    avaliacao_motorista  INT   -- 1 a 5 (motorista avaliou o passageiro)
);

CREATE INDEX idx_corridas_passageiro ON corridas(passageiro_id);
CREATE INDEX idx_corridas_motorista  ON corridas(motorista_id);
CREATE INDEX idx_corridas_status     ON corridas(status);
CREATE INDEX idx_corridas_criado_em  ON corridas(criado_em DESC);

CREATE INDEX idx_corridas_origem_gist  ON corridas USING GIST (origem);
CREATE INDEX idx_corridas_destino_gist ON corridas USING GIST (destino);

COMMENT ON TABLE corridas IS 'Registo de todas as corridas do Txapita Ride';
