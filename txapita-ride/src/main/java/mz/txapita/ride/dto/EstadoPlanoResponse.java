package mz.txapita.ride.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Estado do plano atual do motorista.
 * Se temPlanoAtivo = false, o motorista NÃO pode ficar online.
 */
public record EstadoPlanoResponse(
        Boolean temPlanoAtivo,
        Long assinaturaId,
        Long planoId,
        String planoNome,
        String planoCodigo,
        Integer raioKm,
        BigDecimal precoMeticais,
        LocalDateTime dataExpiracao,
        Long diasRestantes,
        String mensagem    // ex: "Plano expira em 5 dias"
) {
    public static EstadoPlanoResponse semPlano() {
        return new EstadoPlanoResponse(
                false, null, null, null, null, null, null, null, null,
                "Sem plano ativo. Escolhe um plano para começar a receber pedidos."
        );
    }
}
