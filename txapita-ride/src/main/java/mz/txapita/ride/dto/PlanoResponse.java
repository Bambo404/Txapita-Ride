package mz.txapita.ride.dto;

import mz.txapita.ride.entity.Plano;

import java.math.BigDecimal;

/**
 * Resposta com dados do plano + cálculo de poupança
 * em relação ao plano diário equivalente.
 */
public record PlanoResponse(
        Long id,
        String codigo,
        String nome,
        String descricao,
        Integer duracaoHoras,
        Integer raioKm,
        BigDecimal precoMeticais,
        BigDecimal precoPorDia,
        Boolean ativo,
        Boolean destaque,
        Integer ordem,
        // Poupança em relação ao diário
        String textoPoupanca    // ex: "Poupas 3.700 MT"
) {
    public static PlanoResponse from(Plano p, Plano diarioEquivalente) {
        String textoPoupanca = null;

        // Só calcula poupança para planos com duração > 24h
        if (diarioEquivalente != null && p.getDuracaoHoras() > 24) {
            long diasDoPlano = p.getDuracaoHoras() / 24;
            BigDecimal custoSeFosseDiario = diarioEquivalente.getPrecoMeticais()
                    .multiply(BigDecimal.valueOf(diasDoPlano));
            BigDecimal poupanca = custoSeFosseDiario.subtract(p.getPrecoMeticais());

            if (poupanca.compareTo(BigDecimal.ZERO) > 0) {
                textoPoupanca = String.format("Poupas %s MT",
                        poupanca.setScale(0, java.math.RoundingMode.HALF_UP).toPlainString());
            }
        }

        return new PlanoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNome(),
                p.getDescricao(),
                p.getDuracaoHoras(),
                p.getRaioKm(),
                p.getPrecoMeticais(),
                p.getPrecoPorDia(),
                p.getAtivo(),
                p.getDestaque(),
                p.getOrdem(),
                textoPoupanca
        );
    }

    public static PlanoResponse from(Plano p) {
        return from(p, null);
    }
}
