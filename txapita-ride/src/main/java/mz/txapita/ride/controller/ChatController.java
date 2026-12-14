package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.EnviarMensagemRequest;
import mz.txapita.ride.dto.MensagemResponse;
import mz.txapita.ride.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Envia uma mensagem no chat.
     */
    @PostMapping("/enviar")
    public ResponseEntity<?> enviar(Authentication auth,
                                    @Valid @RequestBody EnviarMensagemRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            MensagemResponse resp = chatService.enviar(motoristaId, req);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Lista o histórico de mensagens de uma sala.
     * Ex: /api/chat/GERAL?pagina=0&tamanho=50
     */
    @GetMapping("/{sala}")
    public ResponseEntity<List<MensagemResponse>> historico(
            @PathVariable String sala,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamanho) {
        return ResponseEntity.ok(chatService.historico(sala, pagina, tamanho));
    }
}
