package mz.txapita.ride.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import mz.txapita.ride.entity.DestinoAviso;

public record EnviarAvisoMassaRequest(
        @NotNull DestinoAviso destino,
        @NotNull @Valid EnviarAvisoRequest aviso
) {}
