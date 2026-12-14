package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmarPagamentoRequest(
        @NotBlank String referenciaTransacao
) {}
