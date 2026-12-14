-- ============================================================
-- V6 - Tabela de pagamentos de assinatura
-- ============================================================
-- Fluxo manual: motorista escolhe plano, paga via M-Pesa/e-Mola,
-- insere o ID da transação; admin confirma no dashboard.

CREATE TABLE pagamentos_assinatura (
    id                  BIGSERIAL PRIMARY KEY,
    motorista_id        BIGINT       NOT NULL REFERENCES motoristas(id) ON DELETE CASCADE,
    tipo_plano          VARCHAR(30)  NOT NULL,   -- CENTRO | EXPANSAO | ILIMITADO_24H | FLEX
    valor_meticais      NUMERIC(10,2) NOT NULL,
    metodo_pagamento    VARCHAR(20)  NOT NULL,   -- M_PESA | E_MOLA
    numero_pagador      VARCHAR(20)  NOT NULL,   -- nº que enviou o dinheiro
    referencia_transacao VARCHAR(100),           -- ID M-Pesa/e-Mola (inserido pelo motorista)

    status              VARCHAR(30)  NOT NULL DEFAULT 'PENDENTE_PAGAMENTO',
                        -- PENDENTE_PAGAMENTO | PENDENTE_APROVACAO
                        -- APROVADO | REJEITADO | EXPIRADO

    assinatura_id       BIGINT       REFERENCES assinaturas(id),
    observacao_admin    VARCHAR(255),

    criado_em           TIMESTAMP    NOT NULL DEFAULT NOW(),
    confirmado_em       TIMESTAMP,   -- quando o motorista enviou o ID transação
    aprovado_em         TIMESTAMP    -- quando o admin aprovou
);

CREATE INDEX idx_pag_ass_motorista ON pagamentos_assinatura(motorista_id);
CREATE INDEX idx_pag_ass_status    ON pagamentos_assinatura(status);

COMMENT ON TABLE pagamentos_assinatura IS 'Pagamentos manuais de assinatura via M-Pesa/e-Mola (fluxo semi-automático)';
