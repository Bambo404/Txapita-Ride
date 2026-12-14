package mz.txapita.ride.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


/**
 * Configuração do WebSocket STOMP do Txapita Ride.
 *
 * Dois endpoints:
 *   /ws        -> com SockJS (para o PWA web)
 *   /ws-native -> WebSocket puro STOMP (para o Flutter)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final CorsProperties corsProperties;

    public WebSocketConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // SockJS (PWA)
        registry.addEndpoint("/ws")
                .setAllowedOrigins(origins())
                .withSockJS();

        // WebSocket nativo STOMP (Flutter)
        registry.addEndpoint("/ws-native")
                .setAllowedOrigins(origins());
    }

    private String[] origins() {
        return corsProperties.getAllowedOrigins().toArray(String[]::new);
    }
}
