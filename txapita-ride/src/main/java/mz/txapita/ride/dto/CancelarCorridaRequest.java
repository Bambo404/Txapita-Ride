package mz.txapita.ride.dto;

/**
 * Pedido de cancelamento de corrida.
 * motivo: obrigatório para motorista, opcional para passageiro.
 */
public record CancelarCorridaRequest(
        String motivo
) {}
