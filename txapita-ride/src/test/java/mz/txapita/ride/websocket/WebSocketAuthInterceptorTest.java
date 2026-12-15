package mz.txapita.ride.websocket;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;
import mz.txapita.ride.repository.CorridaRepository;
import mz.txapita.ride.security.EstadoContaService;
import mz.txapita.ride.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WebSocketAuthInterceptorTest {

    private JwtService jwtService;
    private EstadoContaService estadoContaService;
    private CorridaRepository corridaRepository;
    private WebSocketAuthInterceptor interceptor;
    private final MessageChannel canal = mock(MessageChannel.class);

    @BeforeEach
    void configurar() {
        jwtService = mock(JwtService.class);
        estadoContaService = mock(EstadoContaService.class);
        corridaRepository = mock(CorridaRepository.class);
        interceptor = new WebSocketAuthInterceptor(jwtService, estadoContaService, corridaRepository);
    }

    private Message<byte[]> connect(String authorization) {
        StompHeaderAccessor acc = StompHeaderAccessor.create(StompCommand.CONNECT);
        if (authorization != null) acc.addNativeHeader("Authorization", authorization);
        acc.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], acc.getMessageHeaders());
    }

    private Message<byte[]> subscribe(Long userId, String tipo, String destino) {
        StompHeaderAccessor acc = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
        acc.setDestination(destino);
        acc.setUser(new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + tipo))));
        return MessageBuilder.createMessage(new byte[0], acc.getMessageHeaders());
    }

    @Test
    void connectSemTokenERejeitado() {
        assertThrows(MessageDeliveryException.class, () -> interceptor.preSend(connect(null), canal));
    }

    @Test
    void connectComTokenValidoDefineUtilizador() {
        Claims claims = Jwts.claims().add(Map.of("uid", 5L, "tipo", "PASSAGEIRO")).build();
        when(jwtService.validarAccessToken("abc")).thenReturn(claims);
        when(estadoContaService.contaAtiva("PASSAGEIRO", 5L)).thenReturn(true);

        Message<?> msg = interceptor.preSend(connect("Bearer abc"), canal);

        assertNotNull(StompHeaderAccessor.wrap(msg).getUser());
    }

    @Test
    void passageiroNaoSubscreveCorridaDeOutro() {
        Corrida c = Corrida.builder().id(1L).passageiroId(5L).status(StatusCorrida.ACEITA).build();
        when(corridaRepository.findById(1L)).thenReturn(Optional.of(c));

        assertDoesNotThrow(() -> interceptor.preSend(subscribe(5L, "PASSAGEIRO", "/topic/corrida/1"), canal));
        assertThrows(MessageDeliveryException.class,
                () -> interceptor.preSend(subscribe(6L, "PASSAGEIRO", "/topic/corrida/1"), canal));
    }

    @Test
    void motoristaSoSubscreveOProprioTopico() {
        assertDoesNotThrow(() -> interceptor.preSend(subscribe(8L, "MOTORISTA", "/topic/motorista/8"), canal));
        assertThrows(MessageDeliveryException.class,
                () -> interceptor.preSend(subscribe(9L, "MOTORISTA", "/topic/motorista/8"), canal));
        assertThrows(MessageDeliveryException.class,
                () -> interceptor.preSend(subscribe(5L, "PASSAGEIRO", "/topic/motoristas"), canal));
        assertThrows(MessageDeliveryException.class,
                () -> interceptor.preSend(subscribe(5L, "PASSAGEIRO", "/topic/chat/GERAL"), canal));
    }
}
