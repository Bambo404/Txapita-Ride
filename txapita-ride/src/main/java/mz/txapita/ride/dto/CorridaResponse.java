package mz.txapita.ride.dto;

import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CorridaResponse(
        Long id,
        Long passageiroId,
        Long motoristaId,
        Double origemLat,
        Double origemLng,
        Double destinoLat,
        Double destinoLng,
        String origemEndereco,
        String destinoEndereco,
        BigDecimal valorOferecido,
        BigDecimal valorOriginal,
        BigDecimal valorFinal,
        Boolean modoUrgente,
        Boolean bagagem,
        mz.txapita.ride.entity.TipoVeiculo tipoVeiculo,
        StatusCorrida status,
        String pinValidacao,
        LocalDateTime criadoEm,
        LocalDateTime aceitoEm,
        LocalDateTime inicioEm,
        LocalDateTime fimEm,
        // Cancelamento
        String motivoCancelamento,
        BigDecimal taxaCancelamento,
        Boolean taxaPendente,
        LocalDateTime canceladoEm,
        String canceladoPor,
        // Avaliações
        Integer avaliacaoPassageiro,
        Integer avaliacaoMotorista,
        String comentarioPassageiro,
        String comentarioMotorista,
        LocalDateTime avaliadoEmPassageiro,
        LocalDateTime avaliadoEmMotorista,
        // Motorista
        String motoristaNome,
        Double motoristaAvaliacao,
        String motoristaTipoVeiculo,
        String motoristaMatricula,
        // Emergência
        LocalDateTime emergenciaAcionadaEm,
        String emergenciaAcionadaPor,
        Double emergenciaLat,
        Double emergenciaLng,
        String audioEmergenciaUrl,
        Boolean emergenciaResolvida,
        LocalDateTime emergenciaResolvidaEm,
        String emergenciaObservacao,
        // Só para o passageiro dono da corrida
        String tokenPartilha
) {
    /**
     * Resposta sem dados privados (PIN e token de partilha).
     * Usar em broadcasts WebSocket e para quem não é o passageiro.
     */
    public static CorridaResponse from(Corrida c) {
        return from(c, false);
    }

    public static CorridaResponse from(Corrida c, boolean incluirDadosPrivados) {
        return new CorridaResponse(
                c.getId(),
                c.getPassageiroId(),
                c.getMotoristaId(),
                c.getOrigem() != null ? c.getOrigem().getY() : null,
                c.getOrigem() != null ? c.getOrigem().getX() : null,
                c.getDestino() != null ? c.getDestino().getY() : null,
                c.getDestino() != null ? c.getDestino().getX() : null,
                c.getOrigemEndereco(),
                c.getDestinoEndereco(),
                c.getValorOferecido(),
                c.getValorOriginal(),
                c.getValorFinal(),
                c.getModoUrgente(),
                c.getBagagem(),
                c.getTipoVeiculo(),
                c.getStatus(),
                incluirDadosPrivados ? c.getPinValidacao() : null,
                c.getCriadoEm(),
                c.getAceitoEm(),
                c.getInicioEm(),
                c.getFimEm(),
                c.getMotivoCancelamento(),
                c.getTaxaCancelamento(),
                c.getTaxaPendente(),
                c.getCanceladoEm(),
                c.getCanceladoPor(),
                c.getAvaliacaoPassageiro(),
                c.getAvaliacaoMotorista(),
                c.getComentarioPassageiro(),
                c.getComentarioMotorista(),
                c.getAvaliadoEmPassageiro(),
                c.getAvaliadoEmMotorista(),
                null, // motoristaNome
                null, // motoristaAvaliacao
                null, // motoristaTipoVeiculo
                null, // motoristaMatricula
                c.getEmergenciaAcionadaEm(),
                c.getEmergenciaAcionadaPor(),
                c.getEmergenciaLat(),
                c.getEmergenciaLng(),
                c.getAudioEmergenciaUrl(),
                c.getEmergenciaResolvida(),
                c.getEmergenciaResolvidaEm(),
                c.getEmergenciaObservacao(),
                incluirDadosPrivados ? c.getTokenPartilha() : null
        );
    }
}
