package mz.txapita.ride.dto;

public record AdminAuthResponse(
        String accessToken,
        String email,
        String nome,
        Long id
) {}
