-- ============================================================
-- V7 - Adiciona campo valor_original na tabela corridas
-- ============================================================
-- Quando o motorista faz contraproposta, guardamos o valor
-- original nesta coluna para permitir rejeição sem perder dados.

ALTER TABLE corridas
    ADD COLUMN valor_original NUMERIC(10,2);

COMMENT ON COLUMN corridas.valor_original IS 'Valor oferecido inicialmente pelo passageiro (antes de contraproposta)';
