package mz.txapita.ride.service;

import mz.txapita.ride.dto.AvisoResponse;
import mz.txapita.ride.dto.EnviarAvisoRequest;
import mz.txapita.ride.entity.AvisoMotorista;
import mz.txapita.ride.entity.DestinoAviso;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.entity.EstadoAviso;
import mz.txapita.ride.entity.TipoAviso;
import mz.txapita.ride.repository.AvisoMotoristaRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.websocket.NotificacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AvisoServiceTest {

    private AvisoMotoristaRepository avisoRepository;
    private MotoristaRepository motoristaRepository;
    private NotificacaoService notificacaoService;
    private AvisoService avisoService;

    @BeforeEach
    void configurar() {
        avisoRepository = mock(AvisoMotoristaRepository.class);
        motoristaRepository = mock(MotoristaRepository.class);
        notificacaoService = mock(NotificacaoService.class);
        avisoService = new AvisoService(avisoRepository, motoristaRepository, notificacaoService);
        when(avisoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void enviarGuardaENotificaOMotorista() {
        when(motoristaRepository.existsById(8L)).thenReturn(true);
        LocalDateTime data = LocalDateTime.now().plusDays(2);

        AvisoResponse r = avisoService.enviar(1L, 8L, new EnviarAvisoRequest(
                TipoAviso.INSPECAO, " Inspeção da viatura ", "Traz o livrete.", data, "Sede Txapita"));

        assertEquals("INSPECAO", r.tipo());
        assertEquals("Inspeção da viatura", r.titulo());
        assertEquals("ENVIADO", r.estado());
        verify(notificacaoService).notificarAvisoMotorista(eq(8L), any(AvisoResponse.class));
    }

    @Test
    void inspecaoExigeDataFutura() {
        when(motoristaRepository.existsById(8L)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> avisoService.enviar(1L, 8L,
                new EnviarAvisoRequest(TipoAviso.INSPECAO, "Inspeção", "x", null, null)));
        assertThrows(IllegalArgumentException.class, () -> avisoService.enviar(1L, 8L,
                new EnviarAvisoRequest(TipoAviso.INSPECAO, "Inspeção", "x",
                        LocalDateTime.now().minusHours(1), null)));
        verify(avisoRepository, never()).save(any());
    }

    @Test
    void motoristaInexistenteERejeitado() {
        when(motoristaRepository.existsById(99L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> avisoService.enviar(1L, 99L,
                new EnviarAvisoRequest(TipoAviso.INFORMACAO, "Olá", "x", null, null)));
    }

    @Test
    void motoristaSoRespondeAosSeusAvisos() {
        when(avisoRepository.findByIdAndMotoristaId(5L, 9L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> avisoService.responder(9L, 5L, true, null));
    }

    @Test
    void confirmarEResponderAtualizamEstado() {
        AvisoMotorista aviso = AvisoMotorista.builder().id(5L).motoristaId(8L)
                .titulo("Inspeção").mensagem("x").build();
        when(avisoRepository.findByIdAndMotoristaId(5L, 8L)).thenReturn(Optional.of(aviso));

        AvisoResponse confirmado = avisoService.responder(8L, 5L, true, " ");
        assertEquals("CONFIRMADO", confirmado.estado());
        assertNull(confirmado.resposta());
        assertNotNull(confirmado.lidoEm());

        AvisoResponse respondido = avisoService.responder(8L, 5L, false, "Posso na sexta?");
        assertEquals("RESPONDIDO", respondido.estado());
        assertEquals("Posso na sexta?", respondido.resposta());

        assertThrows(IllegalArgumentException.class, () -> avisoService.responder(8L, 5L, false, ""));
    }

    @Test
    void marcarLidoSoMudaAvisosNovos() {
        AvisoMotorista aviso = AvisoMotorista.builder().id(5L).motoristaId(8L)
                .titulo("t").mensagem("x").estado(EstadoAviso.CONFIRMADO).build();
        when(avisoRepository.findByIdAndMotoristaId(5L, 8L)).thenReturn(Optional.of(aviso));

        assertEquals("CONFIRMADO", avisoService.marcarLido(8L, 5L).estado());
        verify(avisoRepository, never()).save(any());
    }

    private Motorista motorista(long id, StatusMotorista status) {
        Motorista m = new Motorista();
        m.setId(id);
        m.setStatus(status);
        return m;
    }

    @Test
    @SuppressWarnings("unchecked")
    void avisoEmMassaCriaUmAvisoPorMotoristaComOMesmoLote() {
        when(avisoRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));
        when(motoristaRepository.findAll()).thenReturn(List.of(
                motorista(1L, StatusMotorista.APROVADO),
                motorista(2L, StatusMotorista.PENDENTE),
                motorista(3L, StatusMotorista.BANIDO),
                motorista(4L, StatusMotorista.REJEITADO)));

        Map<String, Object> r = avisoService.enviarMassa(1L, DestinoAviso.TODOS,
                new EnviarAvisoRequest(TipoAviso.INFORMACAO, "Feriado", "Sede fechada.", null, null));

        assertEquals(2, r.get("total"));
        verify(notificacaoService).notificarAvisoMotorista(eq(1L), any());
        verify(notificacaoService).notificarAvisoMotorista(eq(2L), any());
        verify(notificacaoService, never()).notificarAvisoMotorista(eq(3L), any());
        verify(avisoRepository).saveAll(argThat(lista -> {
            List<AvisoMotorista> avisos = (List<AvisoMotorista>) lista;
            return avisos.stream().allMatch(a -> r.get("loteId").equals(a.getLoteId()));
        }));
    }

    @Test
    void avisoEmMassaSemMotoristasERejeitado() {
        when(motoristaRepository.findByStatus(StatusMotorista.PENDENTE)).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> avisoService.enviarMassa(1L, DestinoAviso.PENDENTES,
                new EnviarAvisoRequest(TipoAviso.INFORMACAO, "x", "x", null, null)));
    }
}
