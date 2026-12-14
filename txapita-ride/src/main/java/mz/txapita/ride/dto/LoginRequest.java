package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String telefone,
        @NotBlank String senha,
        @NotBlank String tipo  // MOTORISTA | PASSAGEIRO
) {}
