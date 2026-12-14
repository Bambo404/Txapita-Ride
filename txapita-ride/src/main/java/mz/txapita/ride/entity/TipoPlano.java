package mz.txapita.ride.entity;

/**
 * Tipos de plano de assinatura do Txapita Ride.
 */
public enum TipoPlano {
    CENTRO,        // 500 MT/mês - raio 3km
    EXPANSAO,      // 1200 MT/mês - raio 10km
    ILIMITADO_24H, // 1800 MT/mês - ilimitado + noturno
    FLEX           // 20 MT/corrida (pay-per-use)
}
