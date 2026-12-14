package mz.txapita.ride.service;

import mz.txapita.ride.dto.EstimativaRequest;
import mz.txapita.ride.dto.EstimativaResponse;
import mz.txapita.ride.entity.TipoVeiculo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EstimativaService {

    private final ClimaService climaService;

    public EstimativaService(ClimaService climaService) {
        this.climaService = climaService;
    }

    /**
     * Calcula a estimativa com base na distância, tipo de veículo, chuva e hora.
     *
     * Tabela de preços (baseada nos valores reais de Maxixe):
     * ┌──────────┬─────────────────┬─────────────────┐
     * │ Faixa    │ Normal          │ Chuva           │
     * ├──────────┼─────────────────┼─────────────────┤
     * │ MOTO     │ 60-100-120      │ 100-150-170     │
     * │ TXOPELA  │ 100-150-180     │ 150-200-230     │
     * │ TAXI     │ 180-250-300     │ 250-300-350     │
     * └──────────┴─────────────────┴─────────────────┘
     *
     * (min-mediana-max em MT para 0-3km)
     */
    public EstimativaResponse estimar(EstimativaRequest req) {
        // 1. Calcular distância em linha reta
        double km = calcularDistanciaKm(
                req.origemLat(), req.origemLng(),
                req.destinoLat(), req.destinoLng()
        );

        // 2. Tempo estimado (média 20 km/h em Maxixe)
        int tempoMin = (int) Math.max(3, Math.round(km / 20.0 * 60));

        // 3. Verificar chuva
        Map<String, Object> clima = climaService.obterEstadoClima();
        boolean chovendo = Boolean.TRUE.equals(clima.get("chovendo"));
        String intensidade = clima.getOrDefault("intensidade", "NENHUMA").toString();

        // 4. Verificar noite (18h-6h)
        int hora = LocalDateTime.now().getHour();
        boolean noite = hora >= 18 || hora < 6;

        // 5. Calcular faixas
        double[] normal = calcularFaixa(req.tipoVeiculo(), km, false, noite);
        double[] chuva = calcularFaixa(req.tipoVeiculo(), km, true, noite);

        // 6. Extras
        double urgente = Boolean.TRUE.equals(req.modoUrgente()) ? 30 : 0;
        double bagagem = Boolean.TRUE.equals(req.bagagem()) ? 20 : 0;
        double extras = urgente + bagagem;

        // 7. Arredondar e aplicar extras
        BigDecimal minNormal = arredondar(normal[0] + extras);
        BigDecimal medNormal = arredondar(normal[1] + extras);
        BigDecimal maxNormal = arredondar(normal[2] + extras);

        BigDecimal minChuva = arredondar(chuva[0] + extras);
        BigDecimal medChuva = arredondar(chuva[1] + extras);
        BigDecimal maxChuva = arredondar(chuva[2] + extras);

        // 8. Avisos
        List<String> avisos = new ArrayList<>();
        if (chovendo) avisos.add("🌧️ Preço de chuva aplicado — os motoristas aceitam mais rápido");
        if (noite) avisos.add("🌙 Preço noturno aplicado (+50% sobre o normal)");
        if (Boolean.TRUE.equals(req.modoUrgente())) avisos.add("⚡ Modo urgente (+30 MT)");
        if (Boolean.TRUE.equals(req.bagagem())) avisos.add("💼 Bagagem (+20 MT)");

        // 9. Recomendação
        String recomendacao = chovendo
                ? "Oferece próximo do máximo para garantir motorista rápido"
                : "Oferece próximo da mediana para equilíbrio";

        return new EstimativaResponse(
                Math.round(km * 10.0) / 10.0,
                tempoMin,
                minNormal, medNormal, maxNormal,
                minChuva, medChuva, maxChuva,
                chovendo, intensidade, noite,
                recomendacao, avisos
        );
    }

    /**
     * Calcula a faixa [min, mediana, max] para o tipo e distância.
     */
    private double[] calcularFaixa(TipoVeiculo tipo, double km, boolean chuva, boolean noite) {
        // Valores base para 0-3km
        double min, med, max;

        switch (tipo) {
            case MOTO -> {
                min = chuva ? 100 : 60;
                med = chuva ? 150 : 100;
                max = chuva ? 170 : 120;
            }
            case TXOPELA -> {
                min = chuva ? 150 : 100;
                med = chuva ? 200 : 150;
                max = chuva ? 230 : 180;
            }
            case TAXI -> {
                min = chuva ? 250 : 180;
                med = chuva ? 300 : 250;
                max = chuva ? 350 : 300;
            }
            case CHAPA -> {
                min = chuva ? 80 : 50;
                med = chuva ? 120 : 80;
                max = chuva ? 150 : 110;
            }
            default -> {
                min = 100; med = 150; max = 200;
            }
        }

        // Multiplicador por distância
        double multDist;
        if (km <= 3) {
            multDist = 1.0;
        } else if (km <= 5) {
            multDist = 1.3;
        } else if (km <= 10) {
            multDist = 1.7;
        } else if (km <= 15) {
            multDist = 2.2;
        } else {
            multDist = 2.8;
        }

        min *= multDist;
        med *= multDist;
        max *= multDist;

        // Multiplicador noturno (+50%)
        if (noite) {
            min *= 1.5;
            med *= 1.5;
            max *= 1.5;
        }

        return new double[]{min, med, max};
    }

    private BigDecimal arredondar(double v) {
        // Arredonda para múltiplos de 10
        long arredondado = Math.round(v / 10.0) * 10;
        return new BigDecimal(arredondado).setScale(2, RoundingMode.HALF_UP);
    }

    private double calcularDistanciaKm(double lat1, double lng1, double lat2, double lng2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
