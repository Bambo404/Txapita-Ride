package mz.txapita.ride.entity;

public enum EstadoAviso {
    ENVIADO,
    LIDO,
    CONFIRMADO,   // Motorista confirmou (ex.: vai comparecer à inspeção)
    RESPONDIDO    // Motorista respondeu sem confirmar (ex.: pede outra data)
}
