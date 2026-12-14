-- ============================================================
-- V1 - Tabela de Motoristas
-- ============================================================
-- Nota: o campo "localizacao" usa PostGIS (GEOMETRY POINT).
-- O raio de atuação vem da assinatura ativa do motorista.
-- ============================================================

CREATE TABLE motoristas (
    id                  BIGSERIAL PRIMARY KEY,
    nome                VARCHAR(120)    NOT NULL,
    telefone            VARCHAR(20)     NOT NULL UNIQUE,
    email               VARCHAR(120)    UNIQUE,
    senha_hash          VARCHAR(255)    NOT NULL,

    -- Documentos / Identificação
    numero_bi           VARCHAR(30)     NOT NULL UNIQUE,
    numero_carta        VARCHAR(30),
    numero_matricula    VARCHAR(20)     NOT NULL UNIQUE,
    tipo_veiculo        VARCHAR(20)     NOT NULL,   -- TXOPELA | MOTO | TAXI | CHAPA

    -- Estado
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDENTE',
                        -- PENDENTE | APROVADO | REJEITADO | SUSPENSO | BANIDO
    online              BOOLEAN         NOT NULL DEFAULT FALSE,

    -- Geolocalização (PostGIS)
    localizacao         GEOMETRY(Point, 4326),
    ultima_atualizacao_gps TIMESTAMP,

    -- Código de indicação (para referral)
    codigo_indicacao    VARCHAR(20)     UNIQUE,
    indicado_por_id     BIGINT          REFERENCES motoristas(id),

    -- Avaliação
    avaliacao_media     NUMERIC(3,2)    DEFAULT 5.00,
    total_viagens       INT             NOT NULL DEFAULT 0,

    -- Auditoria
    criado_em           TIMESTAMP       NOT NULL DEFAULT NOW(),
    atualizado_em       TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Índice espacial para buscas por raio (ST_DWithin)
CREATE INDEX idx_motoristas_localizacao
    ON motoristas USING GIST (localizacao);

-- Índices de consulta rápida
CREATE INDEX idx_motoristas_status    ON motoristas(status);
CREATE INDEX idx_motoristas_online    ON motoristas(online) WHERE online = TRUE;
CREATE INDEX idx_motoristas_tipo      ON motoristas(tipo_veiculo);

-- Comentários
COMMENT ON TABLE motoristas IS 'Motoristas registados no Txapita Ride';
COMMENT ON COLUMN motoristas.localizacao IS 'Coordenadas GPS atuais (SRID 4326 - WGS84)';
COMMENT ON COLUMN motoristas.codigo_indicacao IS 'Código único para referral (ex: TX-JOAO88)';
