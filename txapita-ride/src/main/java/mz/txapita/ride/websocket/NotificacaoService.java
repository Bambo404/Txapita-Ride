package mz.txapita.ride.websocket;

import mz.txapita.ride.dto.CorridaResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Serviço responsável por enviar notificações em tempo real via WebSocket.
 *
 * Tópicos:
 *   /topic/corrida/{id}        -> atualizações de uma corrida específica
 *   /topic/motorista/{id}      -> notificações diretas a um motorista
 *   /topic/motoristas          -> broadcast para todos os motoristas
 *   /topic/chat/{sala}         -> mensagens de chat
 */
@Service
public class NotificacaoService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificacaoService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Notifica um motorista específico sobre uma nova corrida disponível.
     * Inclui a flag "modoUrgente" para a app saber se deve tocar um som de sirene.
     */
    public void notificarNovaCorrida(Long motoristaId, CorridaResponse corrida) {
        messagingTemplate.convertAndSend(
                "/topic/motorista/" + motoristaId,
                Map.of(
                        "evento", "NOVA_CORRIDA",
                        "modoUrgente", Boolean.TRUE.equals(corrida.modoUrgente()),
                        "corrida", corrida
                )
        );
    }

    public void notificarAtualizacaoCorrida(Long corridaId, CorridaResponse corrida) {
        messagingTemplate.convertAndSend(
                "/topic/corrida/" + corridaId,
                Map.of(
                        "evento", "ATUALIZACAO_CORRIDA",
                        "modoUrgente", Boolean.TRUE.equals(corrida.modoUrgente()),
                        "corrida", corrida
                )
        );
    }

    public void notificarAvisoMotorista(Long motoristaId, Object aviso) {
        messagingTemplate.convertAndSend(
                "/topic/motorista/" + motoristaId,
                Map.of("evento", "AVISO_ADMIN", "aviso", aviso)
        );
    }

    public void broadcastMotoristas(String evento, Object dados) {
        messagingTemplate.convertAndSend(
                "/topic/motoristas",
                Map.of("evento", evento, "dados", dados)
        );
    }

    public void broadcastChat(String sala, Object mensagem) {
        messagingTemplate.convertAndSend(
                "/topic/chat/" + sala,
                mensagem
        );
    }
}
