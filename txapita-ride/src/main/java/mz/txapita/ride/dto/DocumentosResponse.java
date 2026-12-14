package mz.txapita.ride.dto;

import mz.txapita.ride.entity.Motorista;

import java.time.LocalDateTime;

public record DocumentosResponse(
        Long motoristaId,
        String fotoBi,
        String fotoCarta,
        String fotoLivrete,
        String fotoVeiculo,
        String fotoSelfieBi,
        Boolean documentosCompletos,
        LocalDateTime documentosSubmetidosEm,
        String statusMotorista
) {
    public static DocumentosResponse from(Motorista m) {
        return new DocumentosResponse(
                m.getId(),
                m.getFotoBi(),
                m.getFotoCarta(),
                m.getFotoLivrete(),
                m.getFotoVeiculo(),
                m.getFotoSelfieBi(),
                m.getDocumentosCompletos(),
                m.getDocumentosSubmetidosEm(),
                m.getStatus().name()
        );
    }
}
