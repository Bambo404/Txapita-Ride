package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnviarMensagemRequest(
        @NotBlank @Size(max = 50) String sala,
        @NotBlank @Size(max = 1000) String conteudo
) {}
