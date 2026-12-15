package mz.txapita.ride.dto;

import mz.txapita.ride.entity.AvisoMotorista;

import java.time.LocalDateTime;

public record AvisoResponse(
        Long id,
        Long motoristaId,
        String loteId,
        String tipo,
        String titulo,
        String mensagem,
        LocalDateTime dataAgendada,
        String local,
        String estado,
        String resposta,
        LocalDateTime lidoEm,
        LocalDateTime respondidoEm,
        LocalDateTime criadoEm
) {
    public static AvisoResponse from(AvisoMotorista a) {
        return new AvisoResponse(
                a.getId(),
                a.getMotoristaId(),
                a.getLoteId(),
                a.getTipo().name(),
                a.getTitulo(),
                a.getMensagem(),
                a.getDataAgendada(),
                a.getLocal(),
                a.getEstado().name(),
                a.getResposta(),
                a.getLidoEm(),
                a.getRespondidoEm(),
                a.getCriadoEm()
        );
    }
}
