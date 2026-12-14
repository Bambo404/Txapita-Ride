package mz.txapita.ride.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import mz.txapita.ride.entity.TipoVeiculo;

import java.math.BigDecimal;

public record SolicitarCorridaRequest(
        @NotNull Double origemLat,
        @NotNull Double origemLng,
        @NotNull Double destinoLat,
        @NotNull Double destinoLng,
        String origemEndereco,
        String destinoEndereco,
        @NotNull @DecimalMin("10.00") BigDecimal valorOferecido,
        Boolean modoUrgente,
        Boolean bagagem,
        @NotNull TipoVeiculo tipoVeiculo
) {}
