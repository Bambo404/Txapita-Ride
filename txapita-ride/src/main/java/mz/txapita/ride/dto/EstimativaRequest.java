package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotNull;
import mz.txapita.ride.entity.TipoVeiculo;

public record EstimativaRequest(
        @NotNull Double origemLat,
        @NotNull Double origemLng,
        @NotNull Double destinoLat,
        @NotNull Double destinoLng,
        @NotNull TipoVeiculo tipoVeiculo,
        Boolean modoUrgente,
        Boolean bagagem
) {}
