package mz.txapita.ride.dto;

import mz.txapita.ride.entity.ChatMensagem;

import java.time.LocalDateTime;

public record MensagemResponse(
        Long id,
        Long motoristaId,
        String motoristaNome,
        String sala,
        String conteudo,
        String tipo,
        LocalDateTime enviadoEm
) {
    public static MensagemResponse from(ChatMensagem m, String nomeMotorista) {
        return new MensagemResponse(
                m.getId(),
                m.getMotoristaId(),
                nomeMotorista,
                m.getSala(),
                m.getConteudo(),
                m.getTipo(),
                m.getEnviadoEm()
        );
    }
}
