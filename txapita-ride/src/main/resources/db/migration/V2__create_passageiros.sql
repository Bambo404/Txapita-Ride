-- ============================================================
-- V2 - Tabela de Passageiros
-- ============================================================

CREATE TABLE passageiros (
    id                  BIGSERIAL PRIMARY KEY,
    nome                VARCHAR(120)    NOT NULL,
    telefone            VARCHAR(20)     NOT NULL UNIQUE,
    senha_hash          VARCHAR(255)    NOT NULL,

    -- Verificação
    telefone_verificado BOOLEAN         NOT NULL DEFAULT FALSE,
    numero_bi           VARCHAR(30),
    foto_perfil_url     VARCHAR(255),

    -- Carteira móvel (M-Pesa / e-Mola)
    carteira_movel      VARCHAR(20),    -- M_PESA | E_MOLA
    numero_carteira     VARCHAR(20),

    -- Estado
    status              VARCHAR(20)     NOT NULL DEFAULT 'ATIVO',
                        -- ATIVO | SUSPENSO | BANIDO

    -- Avaliação
    avaliacao_media     NUMERIC(3,2)    DEFAULT 5.00,
    total_viagens       INT             NOT NULL DEFAULT 0,

    -- Auditoria
    criado_em           TIMESTAMP       NOT NULL DEFAULT NOW(),
    atualizado_em       TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_passageiros_status ON passageiros(status);

COMMENT ON TABLE passageiros IS 'Passageiros registados no Txapita Ride';
