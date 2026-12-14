package mz.txapita.ride.dto;

import java.math.BigDecimal;

/**
 * Usado para aceitar (contraproposta = null)
 * ou para fazer contraproposta (valor diferente do oferecido).
 */
public record AceitarCorridaRequest(
        BigDecimal contraproposta
) {}
