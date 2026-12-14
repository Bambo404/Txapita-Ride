package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotNull;

public record AtualizarLocalizacaoRequest(
        @NotNull Double latitude,
        @NotNull Double longitude
) {}
