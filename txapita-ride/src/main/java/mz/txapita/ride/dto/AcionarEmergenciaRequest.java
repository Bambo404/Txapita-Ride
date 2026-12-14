package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Pedido de acionamento do Botão de Pânico.
 *
 * latitude/longitude -> localização atual do utilizador que aciona
 * observacao         -> comentário opcional (ex: "Carro suspeito")
 */
public record AcionarEmergenciaRequest(
        @NotNull Double latitude,
        @NotNull Double longitude,
        String observacao
) {}
