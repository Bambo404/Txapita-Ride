package mz.txapita.ride.service;

import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;
import mz.txapita.ride.repository.CorridaRepository;
import mz.txapita.ride.websocket.NotificacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CorridaServiceTest {

    private CorridaRepository corridaRepository;
    private MotoristaService motoristaService;
    private NotificacaoService notificacaoService;
    private PassageiroService passageiroService;
    private CorridaService corridaService;

    @BeforeEach
    void configurar() {
        corridaRepository = mock(CorridaRepository.class);
        motoristaService = mock(MotoristaService.class);
        notificacaoService = mock(NotificacaoService.class);
        passageiroService = mock(PassageiroService.class);
        corridaService = new CorridaService(
                corridaRepository,
                motoristaService,
                notificacaoService,
                passageiroService
        );
    }

    @Test
    void aceitarAtualizaCorridaPendenteAtomicamente() {
        Corrida corrida = Corrida.builder()
                .id(12L)
                .passageiroId(5L)
                .motoristaId(8L)
                .status(StatusCorrida.ACEITA)
                .aceitoEm(LocalDateTime.now())
                .pinValidacao("1234")
                .build();

        when(corridaRepository.aceitarPendente(
                eq(12L),
                eq(8L),
                eq(StatusCorrida.ACEITA),
                eq(StatusCorrida.PENDENTE),
                any(LocalDateTime.class),
                any(String.class)
        )).thenReturn(1);
        when(corridaRepository.findById(12L)).thenReturn(Optional.of(corrida));
        when(motoristaService.obterPorId(8L)).thenReturn(null);

        Corrida resultado = corridaService.aceitar(12L, 8L);

        assertEquals(StatusCorrida.ACEITA, resultado.getStatus());
        assertEquals(8L, resultado.getMotoristaId());
        verify(corridaRepository).aceitarPendente(
                eq(12L),
                eq(8L),
                eq(StatusCorrida.ACEITA),
                eq(StatusCorrida.PENDENTE),
                any(LocalDateTime.class),
                any(String.class)
        );
    }

    @Test
    void aceitarRejeitaSegundaTentativaQuandoCorridaJaFoiAceita() {
        when(corridaRepository.aceitarPendente(
                eq(12L),
                eq(9L),
                eq(StatusCorrida.ACEITA),
                eq(StatusCorrida.PENDENTE),
                any(LocalDateTime.class),
                any(String.class)
        )).thenReturn(0);

        assertThrows(
                IllegalStateException.class,
                () -> corridaService.aceitar(12L, 9L)
        );
    }

    @Test
    void aceitarRejeitaMotoristaSemPlanoOuNaoAprovado() {
        doThrow(new IllegalStateException("Sem plano ativo."))
                .when(motoristaService).validarPodeReceberCorridas(9L);

        assertThrows(IllegalStateException.class, () -> corridaService.aceitar(12L, 9L));
        verify(corridaRepository, never()).aceitarPendente(
                any(), any(), any(), any(), any(), any());
    }

    @Test
    void contraproporRejeitaMotoristaSemPlanoOuNaoAprovado() {
        doThrow(new IllegalStateException("Apenas motoristas APROVADOS."))
                .when(motoristaService).validarPodeReceberCorridas(9L);

        assertThrows(IllegalStateException.class,
                () -> corridaService.contrapropor(12L, 9L, java.math.BigDecimal.TEN));
        verify(corridaRepository, never()).save(any());
    }
}
