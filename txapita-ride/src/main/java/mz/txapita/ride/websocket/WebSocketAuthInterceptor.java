package mz.txapita.ride.websocket;

import io.jsonwebtoken.Claims;
import mz.txapita.ride.repository.CorridaRepository;
import mz.txapita.ride.security.EstadoContaService;
import mz.txapita.ride.security.JwtService;
import mz.txapita.ride.service.CorridaAcesso;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;

/**
 * Autentica o CONNECT STOMP com o JWT (header "Authorization: Bearer ...")
 * e controla quem pode subscrever cada tópico.
 */
@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final String TOPICO_CORRIDA = "/topic/corrida/";
    private static final String TOPICO_MOTORISTA = "/topic/motorista/";
    private static final String TOPICO_MOTORISTAS = "/topic/motoristas";
    private static final String TOPICO_CHAT = "/topic/chat/";

    private final JwtService jwtService;
    private final EstadoContaService estadoContaService;
    private final CorridaRepository corridaRepository;

    public WebSocketAuthInterceptor(JwtService jwtService,
                                    EstadoContaService estadoContaService,
                                    CorridaRepository corridaRepository) {
        this.jwtService = jwtService;
        this.estadoContaService = estadoContaService;
        this.corridaRepository = corridaRepository;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        switch (accessor.getCommand()) {
            case CONNECT -> accessor.setUser(autenticar(accessor));
            case SUBSCRIBE -> autorizarSubscricao(accessor.getUser(), accessor.getDestination());
            case SEND -> throw new MessageDeliveryException("Envio por WebSocket não suportado.");
            default -> { }
        }
        return message;
    }

    private UsernamePasswordAuthenticationToken autenticar(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new MessageDeliveryException("Token em falta.");
        }
        Claims claims;
        try {
            claims = jwtService.validarAccessToken(header.substring(7));
        } catch (Exception e) {
            throw new MessageDeliveryException("Token inválido.");
        }
        Long userId = claims.get("uid", Long.class);
        String tipo = claims.get("tipo", String.class);
        if (!estadoContaService.contaAtiva(tipo, userId)) {
            throw new MessageDeliveryException("Conta bloqueada.");
        }
        return new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + tipo)));
    }

    private void autorizarSubscricao(Principal user, String destino) {
        if (!(user instanceof UsernamePasswordAuthenticationToken auth) || destino == null) {
            throw new MessageDeliveryException("Não autenticado.");
        }
        Long userId = (Long) auth.getPrincipal();
        String tipo = auth.getAuthorities().iterator().next().getAuthority().substring(5);

        boolean permitido;
        if (destino.startsWith(TOPICO_CORRIDA)) {
            Long corridaId = parseId(destino.substring(TOPICO_CORRIDA.length()));
            permitido = corridaId != null && corridaRepository.findById(corridaId)
                    .map(c -> CorridaAcesso.podeVer(c, userId, tipo))
                    .orElse(false);
        } else if (destino.startsWith(TOPICO_MOTORISTA)) {
            permitido = "MOTORISTA".equals(tipo)
                    && userId.equals(parseId(destino.substring(TOPICO_MOTORISTA.length())));
        } else if (destino.equals(TOPICO_MOTORISTAS)) {
            permitido = "MOTORISTA".equals(tipo) || "ADMIN".equals(tipo);
        } else if (destino.startsWith(TOPICO_CHAT)) {
            permitido = "MOTORISTA".equals(tipo);
        } else {
            permitido = false;
        }

        if (!permitido) {
            throw new MessageDeliveryException("Sem permissão para subscrever " + destino);
        }
    }

    private static Long parseId(String valor) {
        try {
            return Long.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
