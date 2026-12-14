package mz.txapita.ride.service;

import mz.txapita.ride.dto.EnviarMensagemRequest;
import mz.txapita.ride.dto.MensagemResponse;
import mz.txapita.ride.entity.ChatMensagem;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.repository.ChatMensagemRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.websocket.NotificacaoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ChatMensagemRepository chatRepository;
    private final MotoristaRepository motoristaRepository;
    private final NotificacaoService notificacaoService;

    public ChatService(ChatMensagemRepository chatRepository,
                       MotoristaRepository motoristaRepository,
                       NotificacaoService notificacaoService) {
        this.chatRepository = chatRepository;
        this.motoristaRepository = motoristaRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public MensagemResponse enviar(Long motoristaId, EnviarMensagemRequest req) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));

        ChatMensagem msg = ChatMensagem.builder()
                .motoristaId(motoristaId)
                .sala(req.sala())
                .conteudo(req.conteudo())
                .tipo("TEXTO")
                .build();

        ChatMensagem saved = chatRepository.save(msg);
        MensagemResponse dto = MensagemResponse.from(saved, m.getNome());

        // Broadcast para todos os subscritores da sala
        notificacaoService.broadcastChat(req.sala(), dto);

        return dto;
    }

    public List<MensagemResponse> historico(String sala, int pagina, int tamanho) {
        Pageable pageable = PageRequest.of(pagina, tamanho);
        Page<ChatMensagem> page = (sala == null || sala.isBlank())
                ? chatRepository.findAllByOrderByEnviadoEmDesc(pageable)
                : chatRepository.findBySalaOrderByEnviadoEmDesc(sala, pageable);

        return page.getContent().stream()
                .map(msg -> {
                    String nome = motoristaRepository.findById(msg.getMotoristaId())
                            .map(Motorista::getNome)
                            .orElse("Desconhecido");
                    return MensagemResponse.from(msg, nome);
                })
                .toList();
    }
}
