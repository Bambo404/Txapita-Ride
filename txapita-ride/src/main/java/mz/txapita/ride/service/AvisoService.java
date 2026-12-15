package mz.txapita.ride.service;

import mz.txapita.ride.dto.AvisoResponse;
import mz.txapita.ride.dto.EnviarAvisoRequest;
import mz.txapita.ride.entity.AvisoMotorista;
import mz.txapita.ride.entity.EstadoAviso;
import mz.txapita.ride.entity.TipoAviso;
import mz.txapita.ride.repository.AvisoMotoristaRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.websocket.NotificacaoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
        if (req.tipo() == TipoAviso.INSPECAO && req.dataAgendada() == null) {
            throw new IllegalArgumentException("Indica a data e hora da inspeção.");
        }
        if (req.dataAgendada() != null && req.dataAgendada().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data agendada já passou.");
        }
        AvisoMotorista aviso = avisoRepository.save(AvisoMotorista.builder()
                .motoristaId(motoristaId)
                .adminId(adminId)
                .tipo(req.tipo())
                .titulo(req.titulo().trim())
                .mensagem(req.mensagem().trim())
                .dataAgendada(req.dataAgendada())
                .local(req.local() != null && !req.local().isBlank() ? req.local().trim() : null)
                .build());
        AvisoResponse resposta = AvisoResponse.from(aviso);
        notificacaoService.notificarAvisoMotorista(motoristaId, resposta);
        return resposta;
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
