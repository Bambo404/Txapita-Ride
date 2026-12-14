package mz.txapita.ride.entity;

/**
 * Estados possíveis de uma corrida.
 */
public enum StatusCorrida {
    PENDENTE,               // Passageiro pediu, à espera de motorista
    CONTRAPROPOSTA,         // Motorista fez contraproposta, à espera do passageiro
    ACEITA,                 // Motorista aceitou, a caminho do embarque
    EM_ANDAMENTO,           // Passageiro embarcou (PIN validado)
    CONCLUIDA,              // Viagem terminou
    CANCELADA_PASSAGEIRO,   // Passageiro cancelou
    CANCELADA_MOTORISTA,    // Motorista cancelou
    EMERGENCIA_CRITICA      // Botão de pânico acionado
}
