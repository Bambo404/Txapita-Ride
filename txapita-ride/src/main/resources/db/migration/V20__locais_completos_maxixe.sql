-- ============================================================
-- V20 - Lista completa de locais de referência de Maxixe
-- ============================================================

-- Limpar tudo e recriar (para evitar duplicados)
DELETE FROM locais_referencia;

-- ============================================================
-- 🎓 EDUCAÇÃO (11)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Universidade Save - Maxixe', 'FACULDADE', 'Campus universitário', -23.8612, 35.3548),
('Escola Secundária 29 de Setembro da Maxixe', 'FACULDADE', 'Escola secundária', -23.8628, 35.3432),
('Universidade Metodista Unida de Moçambique - Maxixe', 'FACULDADE', 'Universidade', -23.8635, 35.3495),
('Escola Secundária Acordos de Lusaka', 'FACULDADE', 'Escola secundária', -23.8650, 35.3440),
('Escola Primária de Maxixe', 'FACULDADE', 'Escola primária', -23.8640, 35.3460),
('Cantinho da Rose', 'FACULDADE', 'Escola infantil', -23.8620, 35.3480),
('One World Academy (OWA)', 'FACULDADE', 'Escola internacional', -23.8660, 35.3510),
('Escola Secundária 18 de Novembro - Maxixe', 'FACULDADE', 'Escola secundária', -23.8630, 35.3420),
('Escola Secundária 1 de Maio - Maxixe', 'FACULDADE', 'Escola secundária', -23.8605, 35.3455),
('Escola Secundária Marcelino dos Santos - Maxixe', 'FACULDADE', 'Escola secundária', -23.8670, 35.3470);

-- ============================================================
-- 🛒 MERCADOS (7)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Mercado Central de Maxixe', 'MERCADO', 'Mercado principal', -23.8625, 35.3452),
('Mercado do Peixe', 'MERCADO', 'Mercado de peixe', -23.8655, 35.3485),
('Mercado 2000/Tsuwula', 'MERCADO', 'Mercado', -23.8610, 35.3470),
('Mercado Zimpezo', 'MERCADO', 'Mercado', -23.8675, 35.3440),
('Mercado Dumba-nengue', 'MERCADO', 'Mercado', -23.8600, 35.3450),
('Number One', 'MERCADO', 'Loja', -23.8628, 35.3465),
('China Mall', 'MERCADO', 'Centro comercial', -23.8608, 35.3485);

-- ============================================================
-- 🏛️ SERVIÇOS (29)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Comando Municipal da Maxixe', 'SERVICO', 'Comando', -23.8630, 35.3455),
('Ponte Maxixe - Inhambane', 'SERVICO', 'Ponte sobre a baía', -23.8570, 35.3505),
('Posto Policial da Maxixe', 'SERVICO', 'Polícia', -23.8638, 35.3442),
('Chapa Stop - Centro', 'SERVICO', 'Paragem de chapas', -23.8628, 35.3468),
('Chapa Quente', 'SERVICO', 'Restaurante', -23.8620, 35.3465),
('Pousada - Maxixe', 'SERVICO', 'Pousada', -23.8640, 35.3455),
('KFC - Maxixe', 'SERVICO', 'Restaurante', -23.8612, 35.3475),
('Stop', 'SERVICO', 'Paragem', -23.8625, 35.3470),
('Tsaka', 'SERVICO', 'Paragem', -23.8635, 35.3480),
('Oceano', 'SERVICO', 'Restaurante', -23.8655, 35.3510),
('Ganha Pouco', 'SERVICO', 'Loja', -23.8628, 35.3445),
('Socopol', 'SERVICO', 'Loja', -23.8632, 35.3450),
('Padaria Online', 'SERVICO', 'Padaria', -23.8625, 35.3455),
('Padaria Chambone', 'SERVICO', 'Padaria', -23.8700, 35.3480),
('Padaria Maranata', 'SERVICO', 'Padaria', -23.8610, 35.3445),
('INSS', 'SERVICO', 'Segurança social', -23.8630, 35.3460),
('Conselho Municipal da Cidade de Maxixe', 'SERVICO', 'Administração', -23.8632, 35.3450),
('Urbanização', 'SERVICO', 'Bairro administrativo', -23.8600, 35.3400),
('Tribunal', 'SERVICO', 'Tribunal', -23.8640, 35.3455),
('Conservatória', 'SERVICO', 'Registo', -23.8635, 35.3448),
('Migração', 'SERVICO', 'Serviço de migração', -23.8638, 35.3452),
('BIM - Conselho Municipal', 'SERVICO', 'Banco', -23.8630, 35.3462),
('BIM - Pousada', 'SERVICO', 'Banco', -23.8640, 35.3458),
('BIM - Maranata', 'SERVICO', 'Banco', -23.8610, 35.3448),
('Standard Bank', 'SERVICO', 'Banco', -23.8628, 35.3470),
('ABSA', 'SERVICO', 'Banco', -23.8622, 35.3462),
('FNB', 'SERVICO', 'Banco', -23.8635, 35.3465),
('Letshego', 'SERVICO', 'Instituição financeira', -23.8625, 35.3458),
('Socremo', 'SERVICO', 'Instituição financeira', -23.8638, 35.3442);

-- ============================================================
-- 🏥 SAÚDE (2)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Hospital Rural de Maxixe', 'HOSPITAL', 'Hospital principal', -23.8645, 35.3425),
('Hospital de Saúde de Chicuque', 'HOSPITAL', 'Hospital', -23.8765, 35.3285);

-- ============================================================
-- 🏨 HOTÉIS (2)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Hotel Harry', 'HOTEL', 'Hotel', -23.8650, 35.3490),
('Hotel Farmars', 'HOTEL', 'Hotel', -23.8645, 35.3500);

-- ============================================================
-- 🏘️ BAIRROS (35)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Rumbana', 'BAIRRO', 'Bairro autónomo', -23.8555, 35.3300),
('Macuamene', 'BAIRRO', 'Bairro autónomo', -23.8480, 35.3340),
('Macupula', 'BAIRRO', 'Bairro autónomo', -23.8700, 35.3300),
('Malalane', 'BAIRRO', 'Bairro autónomo', -23.8750, 35.3400),
('Nhamaxaxa', 'BAIRRO', 'Bairro autónomo', -23.8720, 35.3520),
('Nhambiho', 'BAIRRO', 'Bairro autónomo', -23.8480, 35.3480),
('Chambone 1 (Chambone A)', 'BAIRRO', 'Localidade de Chambone', -23.8690, 35.3485),
('Chambone 2 (Chambone B)', 'BAIRRO', 'Localidade de Chambone', -23.8710, 35.3500),
('Chambone 3', 'BAIRRO', 'Localidade de Chambone', -23.8730, 35.3470),
('Chambone Z', 'BAIRRO', 'Localidade de Chambone', -23.8750, 35.3445),
('Eduardo Mondlane', 'BAIRRO', 'Localidade de Chambone', -23.8680, 35.3460),
('Mabil', 'BAIRRO', 'Localidade de Mabil', -23.8560, 35.3320),
('Dambo', 'BAIRRO', 'Localidade de Mabil', -23.8520, 35.3260),
('Mafalala', 'BAIRRO', 'Localidade de Mabil', -23.8590, 35.3250),
('Tinga-Tinga', 'BAIRRO', 'Localidade de Mabil', -23.8490, 35.3350),
('Nhabanda', 'BAIRRO', 'Localidade de Nhabanda', -23.8680, 35.3250),
('Mogue', 'BAIRRO', 'Localidade de Nhabanda', -23.8720, 35.3190),
('Sahane', 'BAIRRO', 'Localidade de Nhabanda', -23.8740, 35.3260),
('Sarene', 'BAIRRO', 'Localidade de Nhabanda', -23.8660, 35.3160),
('Nhaguiviga', 'BAIRRO', 'Localidade de Nhaguiviga', -23.8440, 35.3420),
('Rumbana II', 'BAIRRO', 'Localidade de Nhaguiviga', -23.8420, 35.3380),
('Nhambanda', 'BAIRRO', 'Localidade de Nhaguiviga', -23.8470, 35.3400),
('Nhambiua', 'BAIRRO', 'Localidade de Nhaguiviga', -23.8400, 35.3450),
('Bembe', 'BAIRRO', 'Localidade de Bembe', -23.8560, 35.3560),
('Agostinho Neto', 'BAIRRO', 'Localidade de Bembe', -23.8590, 35.3580),
('Bato', 'BAIRRO', 'Localidade de Bembe', -23.8530, 35.3540),
('Barane', 'BAIRRO', 'Localidade de Bembe', -23.8610, 35.3600),
('Chicuque', 'BAIRRO', 'Localidade de Bembe', -23.8765, 35.3285),
('Cuguana', 'BAIRRO', 'Localidade de Bembe', -23.8620, 35.3620),
('Joacane', 'BAIRRO', 'Localidade de Bembe', -23.8510, 35.3580),
('Manhala', 'BAIRRO', 'Localidade de Bembe', -23.8640, 35.3560),
('Mawewe', 'BAIRRO', 'Localidade de Bembe', -23.8580, 35.3620),
('Teles', 'BAIRRO', 'Localidade de Bembe', -23.8500, 35.3600),
('Mademo', 'BAIRRO', 'Bairro', -23.8450, 35.3350),
('Macuamas', 'BAIRRO', 'Bairro', -23.8600, 35.3300);

-- ============================================================
-- 🏖️ PRAIAS (3)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Praia do Rio de Janeiro - Chicuque', 'PRAIA', 'Praia', -23.8770, 35.3270),
('Praia das Montanhas - Chicuque', 'PRAIA', 'Praia', -23.8780, 35.3260),
('Prainha', 'PRAIA', 'Praia', -23.8760, 35.3255);

-- ============================================================
-- 🏛️ OUTROS (16)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Igreja Metodista Unida de Moçambique - Maxixe', 'OUTRO', 'Igreja', -23.8625, 35.3455),
('Igreja Universal', 'OUTRO', 'Igreja', -23.8630, 35.3470),
('Estádio Municipal', 'OUTRO', 'Estádio', -23.8585, 35.3435),
('Igreja Católica da Maxixe', 'OUTRO', 'Igreja', -23.8632, 35.3455),
('Mesquita Central', 'OUTRO', 'Mesquita', -23.8640, 35.3462),
('Xicandjuanine', 'OUTRO', 'Bairro/Zona', -23.8650, 35.3480),
('Alto Maxixe', 'OUTRO', 'Zona alta', -23.8600, 35.3440),
('Expansão', 'OUTRO', 'Zona em expansão', -23.8700, 35.3450),
('C3', 'OUTRO', 'Zona', -23.8620, 35.3430),
('Langa', 'OUTRO', 'Zona', -23.8655, 35.3425),
('Romos', 'OUTRO', 'Zona', -23.8660, 35.3465),
('Manhala Village', 'OUTRO', 'Bairro', -23.8635, 35.3555),
('Big Brothers', 'OUTRO', 'Restaurante/Bar', -23.8628, 35.3472),
('Escola Nova', 'OUTRO', 'Escola', -23.8650, 35.3445),
('Jardim Municipal', 'OUTRO', 'Jardim', -23.8625, 35.3468);

-- Atualizar timestamp
UPDATE locais_referencia SET criado_em = NOW() WHERE criado_em IS NULL;

SELECT COUNT(*) AS total_locais FROM locais_referencia;
