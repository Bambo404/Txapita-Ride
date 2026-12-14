package mz.txapita.ride.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serviço de clima usando Open-Meteo (grátis, sem chave).
 * Verifica a cada 30 minutos se está a chover em Maxixe.
 */
@Service
public class ClimaService {

    private static final double MAXIXE_LAT = -23.8629;
    private static final double MAXIXE_LNG = 35.3467;
    private static final long CACHE_MS = 30 * 60 * 1000; // 30 minutos

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    // Cache de estações de chuva
    private Map<String, Object> ultimoResultado = null;
    private long ultimoCheck = 0;

    // Override manual (admin ativa)
    private boolean overrideManual = false;
    private long overrideExpira = 0;  // timestamp em ms

    /**
     * Devolve o estado atual do clima em Maxixe.
     * {"chovendo": true/false, "intensidade": "LEVE"/"FORTE"/"NENHUMA", "fonte": "AUTO"/"MANUAL"}
     */
    public Map<String, Object> obterEstadoClima() {
        long agora = System.currentTimeMillis();

        // Verifica override manual primeiro
        if (overrideAtivo()) {
            Map<String, Object> manual = Map.of(
                    "chovendo", true,
                    "intensidade", "MANUAL",
                    "fonte", "MANUAL",
                    "expira_em", new java.util.Date(overrideExpira).toString()
            );
            return manual;
        }

        // Cache de 30 minutos
        if (ultimoResultado != null && (agora - ultimoCheck) < CACHE_MS) {
            return ultimoResultado;
        }

        try {
            String url = String.format(
                    "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current=rain,showers,precipitation,weather_code&timezone=Africa%%2FMaputo",
                    MAXIXE_LAT, MAXIXE_LNG
            );

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            JsonNode root = mapper.readTree(resp.body());
            JsonNode current = root.path("current");

            double chuva = current.path("rain").asDouble(0);
            double aguaceiros = current.path("showers").asDouble(0);
            double precipitacao = current.path("precipitation").asDouble(0);
            int codigoClima = current.path("weather_code").asInt(0);

            // Códigos de chuva (WMO): 51-67, 80-82, 95-99
            boolean chovendoPorCodigo = (codigoClima >= 51 && codigoClima <= 67)
                    || (codigoClima >= 80 && codigoClima <= 82)
                    || (codigoClima >= 95 && codigoClima <= 99);

            boolean chovendo = precipitacao > 0.1 || chuva > 0.1 || aguaceiros > 0.1 || chovendoPorCodigo;

            String intensidade = "NENHUMA";
            if (precipitacao > 5 || chuva > 5) intensidade = "FORTE";
            else if (chovendo) intensidade = "LEVE";

            Map<String, Object> resultado = Map.of(
                    "chovendo", chovendo,
                    "intensidade", intensidade,
                    "fonte", "AUTO",
                    "precipitacao_mm", precipitacao,
                    "codigo_wmo", codigoClima,
                    "verificado_em", LocalDateTime.now().toString()
            );

            ultimoResultado = resultado;
            ultimoCheck = agora;

            return resultado;

        } catch (Exception e) {
            System.err.println("[CLIMA] Erro a consultar Open-Meteo: " + e.getMessage());
            // Fallback: assume que NÃO está a chover (não penaliza ninguém)
            Map<String, Object> fallback = Map.of(
                    "chovendo", false,
                    "intensidade", "NENHUMA",
                    "fonte", "FALLBACK",
                    "erro", e.getMessage()
            );
            return fallback;
        }
    }

    /**
     * Admin ativa "Está a chover" manualmente por X horas.
     */
    public void ativarChuvaManual(int horas) {
        this.overrideManual = true;
        this.overrideExpira = System.currentTimeMillis() + (horas * 60L * 60L * 1000L);
        // Limpa cache para forçar reavaliação
        this.ultimoCheck = 0;
        System.out.println("[CLIMA] Chuva ativada manualmente por " + horas + "h");
    }

    /**
     * Admin desativa "Está a chover" manualmente.
     */
    public void desativarChuvaManual() {
        this.overrideManual = false;
        this.overrideExpira = 0;
        this.ultimoCheck = 0;
        System.out.println("[CLIMA] Chuva manual desativada");
    }

    /**
     * Verifica se o override manual ainda é válido.
     */
    private boolean overrideAtivo() {
        if (!overrideManual) return false;
        if (System.currentTimeMillis() > overrideExpira) {
            this.overrideManual = false;
            return false;
        }
        return true;
    }

}
