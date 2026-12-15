package mz.txapita.ride.service;

import mz.txapita.ride.dto.CorridaResponse;
import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CorridaAcessoTest {

    private Corrida corrida(StatusCorrida status) {
        return Corrida.builder().id(1L).passageiroId(5L).motoristaId(8L)
                .status(status).pinValidacao("1234").build();
    }

    @Test
    void passageiroSoVeAsSuasCorridas() {
        Corrida c = corrida(StatusCorrida.ACEITA);
        assertTrue(CorridaAcesso.podeVer(c, 5L, "PASSAGEIRO"));
        assertFalse(CorridaAcesso.podeVer(c, 6L, "PASSAGEIRO"));
    }

    @Test
    void motoristaVeCorridaAtribuidaOuPendente() {
        assertTrue(CorridaAcesso.podeVer(corrida(StatusCorrida.ACEITA), 8L, "MOTORISTA"));
        assertFalse(CorridaAcesso.podeVer(corrida(StatusCorrida.ACEITA), 9L, "MOTORISTA"));
        assertTrue(CorridaAcesso.podeVer(corrida(StatusCorrida.PENDENTE), 9L, "MOTORISTA"));
    }

    @Test
    void pinSoParaOPassageiroDono() {
        Corrida c = corrida(StatusCorrida.ACEITA);
        assertTrue(CorridaAcesso.veDadosPrivados(c, 5L, "PASSAGEIRO"));
        assertFalse(CorridaAcesso.veDadosPrivados(c, 8L, "MOTORISTA"));
        assertFalse(CorridaAcesso.veDadosPrivados(c, 1L, "ADMIN"));
    }

    @Test
    void respostaPublicaNaoTemPinNemToken() {
        Corrida c = corrida(StatusCorrida.ACEITA);
        assertNull(CorridaResponse.from(c).pinValidacao());
        assertNull(CorridaResponse.from(c).tokenPartilha());
        assertEquals("1234", CorridaResponse.from(c, true).pinValidacao());
        assertNotNull(CorridaResponse.from(c, true).tokenPartilha());
    }
}
