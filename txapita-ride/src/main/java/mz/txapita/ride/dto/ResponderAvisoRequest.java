package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResponderAvisoRequest(
        @NotNull Boolean confirmar,
        @Size(max = 1000) String resposta
) {}
