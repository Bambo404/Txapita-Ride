package mz.txapita.ride.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo,          // MOTORISTA | PASSAGEIRO
        Long id,
        String nome
) {}
