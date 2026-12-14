-- ============================================================
-- V3 - Tabela de Assinaturas (Planos dos Motoristas)
-- ============================================================

CREATE TABLE assinaturas (
    id                  BIGSERIAL PRIMARY KEY,
    motorista_id        BIGINT          NOT NULL REFERENCES motoristas(id) ON DELETE CASCADE,

    tipo_plano          VARCHAR(30)     NOT NULL,
                        -- CENTRO | EXPANSAO | ILIMITADO_24H | FLEX
    raio_km             INT             NOT NULL,   -- 3 | 10 | 999 (ilimitado) | 0 (flex)

    data_inicio         TIMESTAMP       NOT NULL DEFAULT NOW(),
    data_expiracao      TIMESTAMP       NOT NULL,

    ativo               BOOLEAN         NOT NULL DEFAULT TRUE,

    -- Auditoria
    criado_em           TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_assinaturas_motorista ON assinaturas(motorista_id);
CREATE INDEX idx_assinaturas_ativas     ON assinaturas(ativo, data_expiracao)
    WHERE ativo = TRUE;

COMMENT ON TABLE assinaturas IS 'Assinaturas mensais dos motoristas (modelo SaaS)';
COMMENT ON COLUMN assinaturas.raio_km IS 'Raio de atuação em km (999 = ilimitado, 0 = pay-per-use)';
