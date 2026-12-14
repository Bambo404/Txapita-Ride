-- ============================================================
-- V12 - Tipo de veículo escolhido pelo passageiro na corrida
-- ============================================================
-- O passageiro escolhe o tipo (TXOPELA, MOTO, TAXI) e apenas
-- motoristas desse tipo são notificados.

ALTER TABLE corridas
    ADD COLUMN tipo_veiculo VARCHAR(20);

COMMENT ON COLUMN corridas.tipo_veiculo IS 'Tipo de veículo pedido pelo passageiro (TXOPELA, MOTO, TAXI, CHAPA)';
