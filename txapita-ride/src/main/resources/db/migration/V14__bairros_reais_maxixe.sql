-- ============================================================
-- V14 - Bairros reais de Maxixe (substituem os fictícios)
-- ============================================================

-- Remove os bairros antigos
DELETE FROM locais_referencia WHERE categoria = 'BAIRRO';

-- ============================================================
-- BAIRROS AUTÓNOMOS (não pertencem a nenhuma localidade)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Rumbana',      'BAIRRO', 'Bairro autónomo', -23.8580, 35.3220),
('Macuamene',    'BAIRRO', 'Bairro autónomo', -23.8500, 35.3300),
('Macupula',     'BAIRRO', 'Bairro autónomo', -23.8700, 35.3280),
('Malalane',     'BAIRRO', 'Bairro autónomo', -23.8820, 35.3420),
('Nhamaxaxa',    'BAIRRO', 'Bairro autónomo', -23.8720, 35.3520),
('Nhambiho',     'BAIRRO', 'Bairro autónomo', -23.8480, 35.3480);

-- ============================================================
-- LOCALIDADE DE CHAMBONE (sul/sudeste)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Chambone 1 (Chambone A)', 'BAIRRO', 'Localidade de Chambone', -23.8700, 35.3480),
('Chambone 2 (Chambone B)', 'BAIRRO', 'Localidade de Chambone', -23.8720, 35.3500),
('Chambone 3',              'BAIRRO', 'Localidade de Chambone', -23.8740, 35.3470),
('Chambone 4',              'BAIRRO', 'Localidade de Chambone', -23.8760, 35.3440),
('Eduardo Mondlane',        'BAIRRO', 'Localidade de Chambone', -23.8690, 35.3460);

-- ============================================================
-- LOCALIDADE DE MABIL (noroeste)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Mabil',       'BAIRRO', 'Localidade de Mabil', -23.8550, 35.3300),
('Dambo',       'BAIRRO', 'Localidade de Mabil', -23.8520, 35.3260),
('Mafalala',    'BAIRRO', 'Localidade de Mabil', -23.8580, 35.3240),
('Tinga-Tinga', 'BAIRRO', 'Localidade de Mabil', -23.8500, 35.3340);

-- ============================================================
-- LOCALIDADE DE NHABANDA (oeste/sudoeste)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Nhabanda', 'BAIRRO', 'Localidade de Nhabanda', -23.8680, 35.3240),
('Mogue',    'BAIRRO', 'Localidade de Nhabanda', -23.8720, 35.3180),
('Sahane',   'BAIRRO', 'Localidade de Nhabanda', -23.8740, 35.3260),
('Sarene',   'BAIRRO', 'Localidade de Nhabanda', -23.8660, 35.3160);

-- ============================================================
-- LOCALIDADE DE NHAGUIVIGA (norte)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Nhaguiviga',  'BAIRRO', 'Localidade de Nhaguiviga', -23.8450, 35.3420),
('Rumbana II',  'BAIRRO', 'Localidade de Nhaguiviga', -23.8430, 35.3380),
('Nhambanda',   'BAIRRO', 'Localidade de Nhaguiviga', -23.8480, 35.3400),
('Nhambiua',    'BAIRRO', 'Localidade de Nhaguiviga', -23.8410, 35.3450);

-- ============================================================
-- LOCALIDADE DE BEMBE (nordeste, junto à baía)
-- ============================================================
INSERT INTO locais_referencia (nome, categoria, descricao, latitude, longitude) VALUES
('Bembe',            'BAIRRO', 'Localidade de Bembe', -23.8560, 35.3560),
('Agostinho Neto',   'BAIRRO', 'Localidade de Bembe', -23.8590, 35.3580),
('Bato',             'BAIRRO', 'Localidade de Bembe', -23.8530, 35.3540),
('Barane',           'BAIRRO', 'Localidade de Bembe', -23.8610, 35.3600),
('Chicuque',         'BAIRRO', 'Localidade de Bembe', -23.8750, 35.3300),
('Cuguana',          'BAIRRO', 'Localidade de Bembe', -23.8620, 35.3620),
('Joacane',          'BAIRRO', 'Localidade de Bembe', -23.8510, 35.3580),
('Manhala',          'BAIRRO', 'Localidade de Bembe', -23.8640, 35.3560),
('Mawewe',           'BAIRRO', 'Localidade de Bembe', -23.8580, 35.3620),
('Teles',            'BAIRRO', 'Localidade de Bembe', -23.8500, 35.3600);
