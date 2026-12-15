package mz.txapita.ride.entity;

/**
 * Destinatários de um aviso em massa.
 */
public enum DestinoAviso {
    TODOS,       // Todos excepto banidos e rejeitados
    APROVADOS,
    PENDENTES
}
