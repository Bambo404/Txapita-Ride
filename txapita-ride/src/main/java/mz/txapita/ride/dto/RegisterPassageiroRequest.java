package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterPassageiroRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Telefone inválido") String telefone,
        @NotBlank @Size(min = 6, max = 100) String senha
) {}
