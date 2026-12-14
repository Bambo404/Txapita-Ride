package mz.txapita.ride.dto;

import mz.txapita.ride.entity.LocalReferencia;

public record LocalResponse(
        Long id,
        String nome,
        String categoria,
        String descricao,
        Double latitude,
        Double longitude
) {
    public static LocalResponse from(LocalReferencia l) {
        return new LocalResponse(
                l.getId(),
                l.getNome(),
                l.getCategoria(),
                l.getDescricao(),
                l.getLatitude(),
                l.getLongitude()
        );
    }
}
