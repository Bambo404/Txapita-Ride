package mz.txapita.ride.entity;

/**
 * Estados possíveis de um motorista.
 */
public enum StatusMotorista {
    PENDENTE,    // Aguarda aprovação no Dashboard
    APROVADO,    // Pode receber corridas
    REJEITADO,   // Documentos inválidos
    SUSPENSO,    // Temporariamente bloqueado
    BANIDO       // Bloqueio definitivo
}
