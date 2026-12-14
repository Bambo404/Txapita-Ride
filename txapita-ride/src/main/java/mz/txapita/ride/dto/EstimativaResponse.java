package mz.txapita.ride.dto;

import java.math.BigDecimal;
import java.util.List;

public record EstimativaResponse(
        double distanciaKm,
        int tempoMinutos,
        // Intervalo normal
        BigDecimal minimoNormal,
        BigDecimal medianaNormal,
        BigDecimal maximoNormal,
        // Intervalo com chuva
        BigDecimal minimoChuva,
        BigDecimal medianaChuva,
        BigDecimal maximoChuva,
        // Estado
        boolean chovendo,
        String intensidadeChuva,  // NENHUMA, LEVE, FORTE, MANUAL
        boolean noite,
        // Recomendação
        String recomendacao,
        List<String> avisos
) {}
