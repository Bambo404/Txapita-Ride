package mz.txapita.ride.dto;

import java.math.BigDecimal;

public record DashboardMetrics(
        // Motoristas
        long totalMotoristas,
        long motoristasOnline,
        long motoristasAprovados,
        long motoristasPendentes,
        long motoristasSuspensos,
        // Passageiros
        long totalPassageiros,
        // Corridas
        long corridasHoje,
        long corridasMes,
        long corridasTotal,
        long corridasEmAndamento,
        // Financeiro
        BigDecimal receitaMes,
        BigDecimal receitaTotal,
        long pagamentosPendentes
) {}
