package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mz.txapita.ride.entity.TipoAviso;

import java.time.LocalDateTime;

public record EnviarAvisoRequest(
        @NotNull TipoAviso tipo,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 2000) String mensagem,
        LocalDateTime dataAgendada,
        @Size(max = 255) String local
) {}
