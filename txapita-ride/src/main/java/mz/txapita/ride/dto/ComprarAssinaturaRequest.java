package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mz.txapita.ride.entity.TipoPlano;

public record ComprarAssinaturaRequest(
        @NotNull TipoPlano tipoPlano,
        @NotBlank String metodoPagamento,   // M_PESA | E_MOLA
        @NotBlank String numeroPagador
) {}
