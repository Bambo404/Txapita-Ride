package mz.txapita.ride.dto;

import mz.txapita.ride.entity.PagamentoAssinatura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        Long motoristaId,
        String tipoPlano,
        BigDecimal valorMeticais,
        String metodoPagamento,
        String numeroPagador,
        String referenciaTransacao,
        String status,
        Long assinaturaId,
        String observacaoAdmin,
        LocalDateTime criadoEm,
        LocalDateTime confirmadoEm,
        LocalDateTime aprovadoEm
) {
    public static PagamentoResponse from(PagamentoAssinatura p) {
        return new PagamentoResponse(
                p.getId(),
                p.getMotoristaId(),
                p.getTipoPlano().name(),
                p.getValorMeticais(),
                p.getMetodoPagamento(),
                p.getNumeroPagador(),
                p.getReferenciaTransacao(),
                p.getStatus(),
                p.getAssinaturaId(),
                p.getObservacaoAdmin(),
                p.getCriadoEm(),
                p.getConfirmadoEm(),
                p.getAprovadoEm()
        );
    }
}
