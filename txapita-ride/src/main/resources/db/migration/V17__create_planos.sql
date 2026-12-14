-- ============================================================
-- V17 - Tabela de planos + atualização de assinaturas
-- ============================================================

-- 1. Tabela de planos
CREATE TABLE planos (
    id              BIGSERIAL PRIMARY KEY,
    codigo          VARCHAR(30)  NOT NULL UNIQUE,
    nome            VARCHAR(100) NOT NULL,
    descricao       VARCHAR(255),
    duracao_horas   INT          NOT NULL,
    raio_km         INT          NOT NULL,
    preco_meticais  NUMERIC(10,2) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    destaque        BOOLEAN      NOT NULL DEFAULT FALSE,
    ordem           INT          NOT NULL DEFAULT 0,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_planos_ativo ON planos(ativo);
CREATE INDEX idx_planos_ordem ON planos(ordem);

-- 2. Adicionar plano_id em assinaturas
ALTER TABLE assinaturas
    ADD COLUMN plano_id BIGINT REFERENCES planos(id);

-- ============================================================
-- SEED — Planos iniciais (baseados na tabela do Txapita)
-- ============================================================
INSERT INTO planos (codigo, nome, descricao, duracao_horas, raio_km, preco_meticais, destaque, ordem) VALUES
-- Diários
('DIARIO_3KM',  'Diário 3km',   'Vê pedidos a 3km de ti, durante 24h', 24, 3,  139.00, FALSE, 1),
('DIARIO_5KM',  'Diário 5km',   'Vê pedidos a 5km de ti, durante 24h', 24, 5,  187.00, FALSE, 2),
('DIARIO_10KM', 'Diário 10km',  'Vê pedidos a 10km de ti, durante 24h', 24, 10, 263.00, FALSE, 3),

-- Semanais
('SEMANAL_5KM',  'Semanal 5km',  'Vê pedidos a 5km de ti, durante 7 dias',  168, 5,  997.00,  FALSE, 4),
('SEMANAL_10KM', 'Semanal 10km', 'Vê pedidos a 10km de ti, durante 7 dias', 168, 10, 1347.00, TRUE,  5),

-- Mensais
('MENSAL_10KM', 'Mensal 10km', 'Vê pedidos a 10km de ti, durante 30 dias', 720, 10, 4190.00, TRUE,  6),
('MENSAL_15KM', 'Mensal 15km', 'Vê pedidos a 15km de ti, durante 30 dias', 720, 15, 4970.00, FALSE, 7),

-- Anual
('ANUAL_TUDO', 'Anual Ilimitado', 'Vê TODOS os pedidos, em qualquer zona, durante 365 dias', 8760, 999, 42900.00, FALSE, 8);
