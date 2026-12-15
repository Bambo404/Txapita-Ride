package mz.txapita.ride.service;

import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;

/**
 * Regras de quem pode ver uma corrida (REST e WebSocket).
 */
public final class CorridaAcesso {

    private CorridaAcesso() {
    }

    public static boolean podeVer(Corrida c, Long utilizadorId, String tipo) {
        if (c == null || utilizadorId == null || tipo == null) return false;
        return switch (tipo) {
            case "ADMIN" -> true;
            case "PASSAGEIRO" -> utilizadorId.equals(c.getPassageiroId());
            case "MOTORISTA" -> utilizadorId.equals(c.getMotoristaId())
                    || c.getStatus() == StatusCorrida.PENDENTE;
            default -> false;
        };
    }

    /** PIN e token de partilha só para o passageiro dono da corrida. */
    public static boolean veDadosPrivados(Corrida c, Long utilizadorId, String tipo) {
        return c != null && "PASSAGEIRO".equals(tipo) && utilizadorId != null
                && utilizadorId.equals(c.getPassageiroId());
    }
}
