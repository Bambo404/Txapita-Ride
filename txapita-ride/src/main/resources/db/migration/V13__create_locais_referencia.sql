-- ============================================================
-- V13 - Tabela de locais de referência (landmarks)
-- ============================================================

CREATE TABLE locais_referencia (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    categoria   VARCHAR(50),     -- FACULDADE | MERCADO | HOSPITAL | BAIRRO | PRAIA | SERVICO | OUTRO
    descricao   VARCHAR(255),
    latitude    DOUBLE PRECISION NOT NULL,
    longitude   DOUBLE PRECISION NOT NULL,
    ativo       BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_locais_nome ON locais_referencia(LOWER(nome));
CREATE INDEX idx_locais_categoria ON locais_referencia(categoria);

COMMENT ON TABLE locais_referencia IS 'Locais de referência conhecidos (Maxixe e arredores)';

-- ============================================================
-- SEED — Locais conhecidos da Maxixe
-- Coordenadas aproximadas baseadas no centro da Maxixe (-23.8629, 35.3467)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
-- EDUCAÇÃO
('Universidade Save - Maxixe', 'FACULDADE', 'Campus universitário principal', -23.8600, 35.3550),
('Escola Secundária da Maxixe', 'FACULDADE', 'Escola secundária central', -23.8650, 35.3420),

-- MERCADOS
('Mercado Central de Maxixe', 'MERCADO', 'Mercado principal no centro', -23.8620, 35.3450),
('Mercado do Peixe', 'MERCADO', 'Mercado de peixe junto à baía', -23.8640, 35.3480),

-- SAÚDE
('Hospital Rural de Maxixe', 'HOSPITAL', 'Hospital principal do distrito', -23.8650, 35.3420),
('Centro de Saúde de Chicuque', 'HOSPITAL', 'Posto de saúde em Chicuque', -23.8750, 35.3300),

-- TRANSPORTES
('Terminal Rodoviário de Maxixe', 'SERVICO', 'Terminal de chapas e autocarros', -23.8630, 35.3480),
('Estação de Comboio da Maxixe', 'SERVICO', 'Estação ferroviária', -23.8610, 35.3470),
('Ponte Maxixe - Inhambane', 'SERVICO', 'Ponte sobre a baía', -23.8570, 35.3500),

-- BAIRROS
('Bairro Chambone', 'BAIRRO', 'Zona residencial', -23.8700, 35.3500),
('Bairro Mualumane', 'BAIRRO', 'Zona residencial norte', -23.8500, 35.3400),
('Bairro Massane', 'BAIRRO', 'Zona residencial', -23.8680, 35.3350),
('Bairro Rumbane', 'BAIRRO', 'Zona residencial oeste', -23.8560, 35.3320),
('Bairro Nhabanda', 'BAIRRO', 'Zona residencial', -23.8720, 35.3420),
('Bairro Chicuque', 'BAIRRO', 'Zona costeira', -23.8750, 35.3300),

-- PRAIAS / LAZER
('Praia do Chicuque', 'PRAIA', 'Praia principal', -23.8760, 35.3280),
('Jardim Municipal', 'OUTRO', 'Jardim no centro', -23.8625, 35.3470),

-- SERVIÇOS
('Posto Policial da Maxixe', 'SERVICO', 'Esquadra principal', -23.8635, 35.3440),
('Estádio Municipal', 'OUTRO', 'Campo de futebol', -23.8580, 35.3430),
('Chapa Stop - Centro', 'SERVICO', 'Paragem principal de chapas', -23.8628, 35.3465),

-- RELIGIOSOS
('Igreja Católica da Maxixe', 'OUTRO', 'Igreja principal', -23.8632, 35.3455),
('Mesquita Central', 'OUTRO', 'Mesquita no centro', -23.8640, 35.3460);

