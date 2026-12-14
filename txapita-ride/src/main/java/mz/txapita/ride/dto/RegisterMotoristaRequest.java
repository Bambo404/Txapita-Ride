package mz.txapita.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import mz.txapita.ride.entity.TipoVeiculo;

public record RegisterMotoristaRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Telefone inválido") String telefone,
        String email,
        @NotBlank @Size(min = 6, max = 100) String senha,
        @NotBlank String numeroBi,
        String numeroCarta,
        @NotBlank String numeroMatricula,
        @NotNull(message = "Tipo de veículo é obrigatório") TipoVeiculo tipoVeiculo,
        String codigoIndicacaoUsado
) {}
