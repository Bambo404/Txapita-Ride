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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Avisos do admin para motoristas e respostas dos motoristas.
 */
@Service
public class AvisoService {

    private final AvisoMotoristaRepository avisoRepository;
    private final MotoristaRepository motoristaRepository;
    private final NotificacaoService notificacaoService;

    public AvisoService(AvisoMotoristaRepository avisoRepository,
                        MotoristaRepository motoristaRepository,
                        NotificacaoService notificacaoService) {
        this.avisoRepository = avisoRepository;
        this.motoristaRepository = motoristaRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public AvisoResponse enviar(Long adminId, Long motoristaId, EnviarAvisoRequest req) {
        if (!motoristaRepository.existsById(motoristaId)) {
            throw new IllegalArgumentException("Motorista não encontrado.");
        }
        validar(req);
        AvisoResponse resposta = AvisoResponse.from(avisoRepository.save(novoAviso(adminId, motoristaId, null, req)));
        notificacaoService.notificarAvisoMotorista(motoristaId, resposta);
        return resposta;
    }

    /**
     * Cria um aviso igual para cada motorista do destino; todos partilham o mesmo loteId.
     */
    @Transactional
    public Map<String, Object> enviarMassa(Long adminId, DestinoAviso destino, EnviarAvisoRequest req) {
        validar(req);
        List<Motorista> motoristas = switch (destino) {
            case APROVADOS -> motoristaRepository.findByStatus(StatusMotorista.APROVADO);
            case PENDENTES -> motoristaRepository.findByStatus(StatusMotorista.PENDENTE);
            case TODOS -> motoristaRepository.findAll().stream()
                    .filter(m -> m.getStatus() != StatusMotorista.BANIDO
                            && m.getStatus() != StatusMotorista.REJEITADO)
                    .toList();
        };
        if (motoristas.isEmpty()) {
            throw new IllegalArgumentException("Não há motoristas neste grupo.");
        }
        String loteId = UUID.randomUUID().toString();
        List<AvisoMotorista> avisos = avisoRepository.saveAll(motoristas.stream()
                .map(m -> novoAviso(adminId, m.getId(), loteId, req))
                .toList());
        avisos.forEach(a -> notificacaoService.notificarAvisoMotorista(a.getMotoristaId(), AvisoResponse.from(a)));
        return Map.of("loteId", loteId, "total", avisos.size());
    }

    public List<AvisoMotoristaRepository.LoteAvisoResumo> resumirLotes() {
        return avisoRepository.resumirLotes();
    }

    public List<AvisoResponse> listarLote(String loteId) {
        return avisoRepository.findByLoteIdOrderByIdAsc(loteId)
                .stream().map(AvisoResponse::from).toList();
    }

    private void validar(EnviarAvisoRequest req) {
        if (req.tipo() == TipoAviso.INSPECAO && req.dataAgendada() == null) {
            throw new IllegalArgumentException("Indica a data e hora da inspeção.");
        }
        if (req.dataAgendada() != null && req.dataAgendada().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data agendada já passou.");
        }
    }

    private AvisoMotorista novoAviso(Long adminId, Long motoristaId, String loteId, EnviarAvisoRequest req) {
        return AvisoMotorista.builder()
                .motoristaId(motoristaId)
                .adminId(adminId)
                .loteId(loteId)
                .tipo(req.tipo())
                .titulo(req.titulo().trim())
                .mensagem(req.mensagem().trim())
                .dataAgendada(req.dataAgendada())
                .local(req.local() != null && !req.local().isBlank() ? req.local().trim() : null)
                .build();
    }

    public List<AvisoResponse> listar(Long motoristaId) {
        return avisoRepository.findByMotoristaIdOrderByCriadoEmDesc(motoristaId)
                .stream().map(AvisoResponse::from).toList();
    }

    public long contarNaoLidos(Long motoristaId) {
        return avisoRepository.countByMotoristaIdAndEstado(motoristaId, EstadoAviso.ENVIADO);
    }

    @Transactional
    public AvisoResponse marcarLido(Long motoristaId, Long avisoId) {
        AvisoMotorista aviso = obterDoMotorista(motoristaId, avisoId);
        if (aviso.getEstado() == EstadoAviso.ENVIADO) {
            aviso.setEstado(EstadoAviso.LIDO);
            aviso.setLidoEm(LocalDateTime.now());
            avisoRepository.save(aviso);
        }
        return AvisoResponse.from(aviso);
    }

    @Transactional
    public AvisoResponse responder(Long motoristaId, Long avisoId, boolean confirmar, String texto) {
        AvisoMotorista aviso = obterDoMotorista(motoristaId, avisoId);
        String resposta = texto != null && !texto.isBlank() ? texto.trim() : null;
        if (!confirmar && resposta == null) {
            throw new IllegalArgumentException("Escreve uma resposta ou confirma o aviso.");
        }
        LocalDateTime agora = LocalDateTime.now();
        if (aviso.getLidoEm() == null) {
            aviso.setLidoEm(agora);
        }
        aviso.setEstado(confirmar ? EstadoAviso.CONFIRMADO : EstadoAviso.RESPONDIDO);
        aviso.setResposta(resposta);
        aviso.setRespondidoEm(agora);
        return AvisoResponse.from(avisoRepository.save(aviso));
    }

    private AvisoMotorista obterDoMotorista(Long motoristaId, Long avisoId) {
        return avisoRepository.findByIdAndMotoristaId(avisoId, motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Aviso não encontrado."));
    }
}
