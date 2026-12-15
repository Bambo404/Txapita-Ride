package mz.txapita.ride.service;

import mz.txapita.ride.dto.CorridaResponse;
import mz.txapita.ride.dto.SolicitarCorridaRequest;
import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusCorrida;
import mz.txapita.ride.repository.CorridaRepository;
import mz.txapita.ride.websocket.NotificacaoService;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CorridaService {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CorridaRepository corridaRepository;
    private final MotoristaService motoristaService;
    private final NotificacaoService notificacaoService;
    private final PassageiroService passageiroService;

    public CorridaService(CorridaRepository corridaRepository,
                          MotoristaService motoristaService,
                          NotificacaoService notificacaoService,
                          PassageiroService passageiroService) {
        this.corridaRepository = corridaRepository;
        this.motoristaService = motoristaService;
        this.notificacaoService = notificacaoService;
        this.passageiroService = passageiroService;
    }

    /**
     * Passageiro solicita uma corrida.
     *
     * Modo Normal: notifica até 5 motoristas dentro do raio deles.
     * Modo Urgente: notifica até 10 motoristas, com raio expandido e flag
     *               "modoUrgente" para a app tocar som de sirene.
     */
    @Transactional
    public Corrida solicitar(Long passageiroId, SolicitarCorridaRequest req) {
        Point origem = criarPonto(req.origemLat(), req.origemLng());
        Point destino = criarPonto(req.destinoLat(), req.destinoLng());

        boolean urgente = Boolean.TRUE.equals(req.modoUrgente());
        boolean bagagem = Boolean.TRUE.equals(req.bagagem());

        // Soma os extras ao valor base
        BigDecimal valorFinal = req.valorOferecido();
        if (urgente) {
            valorFinal = valorFinal.add(new BigDecimal("30.00"));
        }
        if (bagagem) {
            valorFinal = valorFinal.add(new BigDecimal("20.00"));
        }

        Corrida corrida = Corrida.builder()
                .passageiroId(passageiroId)
                .origem(origem)
                .destino(destino)
                .origemEndereco(req.origemEndereco())
                .destinoEndereco(req.destinoEndereco())
                .valorOferecido(valorFinal)
                .valorOriginal(req.valorOferecido())   // valor base sem urgência
                .modoUrgente(urgente)
                .bagagem(bagagem)
                .tipoVeiculo(req.tipoVeiculo())
                .status(StatusCorrida.PENDENTE)
                .build();

        final Corrida corridaGuardada = corridaRepository.save(corrida);
        final CorridaResponse dto = CorridaResponse.from(corridaGuardada);

        // Modo urgente: notifica mais motoristas para aumentar probabilidade de aceitação rápida
        int limiteMotoristas = urgente ? 10 : 5;

        System.out.println("[DISPATCH-DEBUG] tipoVeiculo=" + req.tipoVeiculo());

        List<Motorista> proximos = motoristaService.motoristasProximos(
                req.origemLat(), req.origemLng(), req.tipoVeiculo(), limiteMotoristas);

        System.out.println("[DISPATCH-DEBUG] motoristas encontrados: " + proximos.size());

        // Notifica cada motorista
        proximos.forEach(m -> notificacaoService.notificarNovaCorrida(m.getId(), dto));

        // Notifica o próprio passageiro
        notificacaoService.notificarAtualizacaoCorrida(corridaGuardada.getId(), dto);

        System.out.println("[DISPATCH" + (urgente ? "-URGENTE" : "") + "] Corrida "
                + corridaGuardada.getId() + " -> " + proximos.size() + " motoristas");

        return corridaGuardada;
    }

    public Corrida buscar(Long id) {
        return corridaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Corrida não encontrada."));
    }

    /**
     * Motorista aceita a corrida pelo valor oferecido.
     */
    @Transactional
    public Corrida aceitar(Long corridaId, Long motoristaId) {
        motoristaService.validarPodeReceberCorridas(motoristaId);
        LocalDateTime aceitoEm = LocalDateTime.now();
        String pin = gerarPin();
        int atualizadas = corridaRepository.aceitarPendente(
                corridaId,
                motoristaId,
                StatusCorrida.ACEITA,
                StatusCorrida.PENDENTE,
                aceitoEm,
                pin
        );
        if (atualizadas != 1) {
            throw new IllegalStateException("Corrida já não está pendente.");
        }
        Corrida saved = buscar(corridaId);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), toResponseComMotorista(saved));
        return saved;
    }

    /**
     * Motorista faz contraproposta de valor.
     * A corrida muda para CONTRAPROPOSTA, à espera do passageiro aceitar/rejeitar.
     */
    @Transactional
    public Corrida contrapropor(Long corridaId, Long motoristaId, BigDecimal novoValor) {
        motoristaService.validarPodeReceberCorridas(motoristaId);
        Corrida c = buscar(corridaId);
        if (c.getStatus() != StatusCorrida.PENDENTE) {
            throw new IllegalStateException("Corrida já não está pendente.");
        }
        if (novoValor == null || novoValor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da contraproposta inválido.");
        }
        // Guarda valor original (só se ainda não foi guardado)
        if (c.getValorOriginal() == null) {
            c.setValorOriginal(c.getValorOferecido());
        }
        c.setMotoristaId(motoristaId);
        c.setValorOferecido(novoValor);
        c.setStatus(StatusCorrida.CONTRAPROPOSTA);
        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Passageiro aceita a contraproposta do motorista.
     * Corrida fica ACEITA com o motorista + PIN.
     */
    @Transactional
    public Corrida aceitarContraproposta(Long corridaId, Long passageiroId) {
        Corrida c = buscar(corridaId);
        if (!passageiroId.equals(c.getPassageiroId())) {
            throw new IllegalStateException("Esta corrida não te pertence.");
        }
        if (c.getStatus() != StatusCorrida.CONTRAPROPOSTA) {
            throw new IllegalStateException("Corrida não tem contraproposta pendente.");
        }
        c.setStatus(StatusCorrida.ACEITA);
        c.setAceitoEm(LocalDateTime.now());
        c.setPinValidacao(gerarPin());
        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Passageiro rejeita a contraproposta.
     * Corrida volta para PENDENTE com o valor original e sem motorista.
     */
    @Transactional
    public Corrida rejeitarContraproposta(Long corridaId, Long passageiroId) {
        Corrida c = buscar(corridaId);
        if (!passageiroId.equals(c.getPassageiroId())) {
            throw new IllegalStateException("Esta corrida não te pertence.");
        }
        if (c.getStatus() != StatusCorrida.CONTRAPROPOSTA) {
            throw new IllegalStateException("Corrida não tem contraproposta pendente.");
        }
        // Restaura o valor original
        if (c.getValorOriginal() != null) {
            c.setValorOferecido(c.getValorOriginal());
        }
        c.setMotoristaId(null);
        c.setStatus(StatusCorrida.PENDENTE);
        Corrida saved = corridaRepository.save(c);

        // Notifica todos os motoristas próximos novamente
        List<Motorista> proximos = motoristaService.motoristasProximos(
                c.getOrigem().getY(), c.getOrigem().getX(), 5);
        CorridaResponse dto = CorridaResponse.from(saved);
        proximos.forEach(m -> notificacaoService.notificarNovaCorrida(m.getId(), dto));
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), dto);
        return saved;
    }

    @Transactional
    public Corrida iniciar(Long corridaId, Long motoristaId, String pin) {
        Corrida c = buscar(corridaId);
        if (!motoristaId.equals(c.getMotoristaId())) {
            throw new IllegalStateException("Esta corrida não pertence a este motorista.");
        }
        if (c.getStatus() != StatusCorrida.ACEITA) {
            throw new IllegalStateException("Corrida não está no estado ACEITA.");
        }
        if (pin == null || !pin.equals(c.getPinValidacao())) {
            throw new IllegalArgumentException("PIN inválido.");
        }
        c.setStatus(StatusCorrida.EM_ANDAMENTO);
        c.setInicioEm(LocalDateTime.now());
        c.setPinValidacao(null);
        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    @Transactional
    public Corrida finalizar(Long corridaId, Long motoristaId, BigDecimal valorFinal) {
        Corrida c = buscar(corridaId);
        if (!motoristaId.equals(c.getMotoristaId())) {
            throw new IllegalStateException("Esta corrida não pertence a este motorista.");
        }
        if (c.getStatus() != StatusCorrida.EM_ANDAMENTO) {
            throw new IllegalStateException("Corrida não está em andamento.");
        }
        c.setStatus(StatusCorrida.CONCLUIDA);
        c.setFimEm(LocalDateTime.now());
        c.setValorFinal(valorFinal != null ? valorFinal : c.getValorOferecido());
        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Cancelamento de corrida com regras de negócio (RN.2).
     *
     * Regras para PASSAGEIRO:
     *   - Se motorista ainda não aceitou -> grátis
     *   - Se cancelar até 2 min após o motorista aceitar -> grátis
     *   - Se cancelar após 2 min -> taxa de 30 MT (pendente para próxima viagem)
     *
     * Regras para MOTORISTA:
     *   - Sempre grátis (para proteger a reputação)
     *   - Motivo obrigatório
     */
    @Transactional
    public Corrida cancelar(Long corridaId, Long utilizadorId, boolean porPassageiro, String motivo) {
        Corrida c = buscar(corridaId);

        if (c.getStatus() == StatusCorrida.CONCLUIDA ||
            c.getStatus() == StatusCorrida.CANCELADA_PASSAGEIRO ||
            c.getStatus() == StatusCorrida.CANCELADA_MOTORISTA) {
            throw new IllegalStateException("Corrida já terminou.");
        }

        // Validação de propriedade
        if (porPassageiro && !utilizadorId.equals(c.getPassageiroId())) {
            throw new IllegalStateException("Esta corrida não te pertence.");
        }
        if (!porPassageiro && !utilizadorId.equals(c.getMotoristaId())) {
            throw new IllegalStateException("Esta corrida não pertence a este motorista.");
        }

        // Motorista: motivo obrigatório
        if (!porPassageiro && (motivo == null || motivo.isBlank())) {
            throw new IllegalArgumentException("Motivo do cancelamento é obrigatório.");
        }

        BigDecimal taxa = BigDecimal.ZERO;
        boolean taxaPendente = false;

        if (porPassageiro) {
            // Passageiro: aplica regra dos 2 minutos
            if (c.getStatus() == StatusCorrida.ACEITA ||
                c.getStatus() == StatusCorrida.EM_ANDAMENTO ||
                c.getStatus() == StatusCorrida.CONTRAPROPOSTA) {

                LocalDateTime referencia = c.getAceitoEm() != null ? c.getAceitoEm() : c.getCriadoEm();
                LocalDateTime limiteGratis = referencia.plusMinutes(2);

                if (LocalDateTime.now().isAfter(limiteGratis)) {
                    taxa = new BigDecimal("30.00");
                    taxaPendente = true;
                }
            }
        }

        c.setStatus(porPassageiro ? StatusCorrida.CANCELADA_PASSAGEIRO : StatusCorrida.CANCELADA_MOTORISTA);
        c.setFimEm(LocalDateTime.now());
        c.setCanceladoEm(LocalDateTime.now());
        c.setCanceladoPor(porPassageiro ? "PASSAGEIRO" : "MOTORISTA");
        c.setMotivoCancelamento(motivo);
        if (taxa.compareTo(BigDecimal.ZERO) > 0) {
            c.setTaxaCancelamento(taxa);
            c.setTaxaPendente(taxaPendente);
        }

        Corrida saved = corridaRepository.save(c);

        // RN.6: se foi o motorista a cancelar, conta para o limite diário
        if (!porPassageiro && c.getMotoristaId() != null) {
            motoristaService.registarCancelamento(c.getMotoristaId());
        }

        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Passageiro avalia o motorista após a corrida ter sido concluída.
     */
    @Transactional
    public Corrida avaliarMotorista(Long corridaId, Long passageiroId, int nota, String comentario) {
        Corrida c = buscar(corridaId);
        if (!passageiroId.equals(c.getPassageiroId())) {
            throw new IllegalStateException("Esta corrida não te pertence.");
        }
        if (c.getStatus() != StatusCorrida.CONCLUIDA) {
            throw new IllegalStateException("Só podes avaliar corridas concluídas.");
        }
        if (c.getAvaliacaoPassageiro() != null) {
            throw new IllegalStateException("Já avaliaste esta corrida.");
        }
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve ser entre 1 e 5.");
        }
        c.setAvaliacaoPassageiro(nota);
        c.setComentarioPassageiro(comentario);
        c.setAvaliadoEmPassageiro(LocalDateTime.now());

        // Atualiza a média do motorista
        atualizarMediaMotorista(c.getMotoristaId(), nota);

        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Motorista avalia o passageiro após a corrida ter sido concluída.
     */
    @Transactional
    public Corrida avaliarPassageiro(Long corridaId, Long motoristaId, int nota, String comentario) {
        Corrida c = buscar(corridaId);
        if (!motoristaId.equals(c.getMotoristaId())) {
            throw new IllegalStateException("Esta corrida não pertence a este motorista.");
        }
        if (c.getStatus() != StatusCorrida.CONCLUIDA) {
            throw new IllegalStateException("Só podes avaliar corridas concluídas.");
        }
        if (c.getAvaliacaoMotorista() != null) {
            throw new IllegalStateException("Já avaliaste esta corrida.");
        }
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve ser entre 1 e 5.");
        }
        c.setAvaliacaoMotorista(nota);
        c.setComentarioMotorista(comentario);
        c.setAvaliadoEmMotorista(LocalDateTime.now());

        // Atualiza a média do passageiro
        atualizarMediaPassageiro(c.getPassageiroId(), nota);

        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }

    /**
     * Recalcula a média do motorista com base na nova nota.
     * Fórmula: novaMedia = (mediaAntiga * totalAvaliacoes + novaNota) / (totalAvaliacoes + 1)
     */
    private void atualizarMediaMotorista(Long motoristaId, int novaNota) {
        if (motoristaId == null) return;
        motoristaService.atualizarMedia(motoristaId, novaNota);
    }

    private void atualizarMediaPassageiro(Long passageiroId, int novaNota) {
        passageiroService.atualizarMedia(passageiroId, novaNota);
    }

    /**
     * Aciona o botão de pânico numa corrida (RN.5).
     *
     * Regras:
     *   - Só pode ser acionado pelo passageiro ou pelo motorista dessa corrida
     *   - Só em corridas ativas (ACEITA, EM_ANDAMENTO)
     *   - Muda o status para EMERGENCIA_CRITICA
     *   - Notifica todos os motoristas num raio de 2km
     *   - Notifica o admin via tópico dedicado
     */
    @Transactional
    public Corrida acionarEmergencia(Long corridaId, Long utilizadorId, boolean porPassageiro,
                                     double latitude, double longitude, String observacao) {
        Corrida c = buscar(corridaId);

        // Validação de propriedade
        if (porPassageiro && !utilizadorId.equals(c.getPassageiroId())) {
            throw new IllegalStateException("Esta corrida não te pertence.");
        }
        if (!porPassageiro && !utilizadorId.equals(c.getMotoristaId())) {
            throw new IllegalStateException("Esta corrida não pertence a este motorista.");
        }

        // Só em corridas ativas
        if (c.getStatus() != StatusCorrida.ACEITA &&
            c.getStatus() != StatusCorrida.EM_ANDAMENTO &&
            c.getStatus() != StatusCorrida.CONTRAPROPOSTA) {
            throw new IllegalStateException("Só podes acionar o pânico em corridas ativas.");
        }

        c.setStatus(StatusCorrida.EMERGENCIA_CRITICA);
        c.setEmergenciaAcionadaEm(LocalDateTime.now());
        c.setEmergenciaAcionadaPor(porPassageiro ? "PASSAGEIRO" : "MOTORISTA");
        c.setEmergenciaLat(latitude);
        c.setEmergenciaLng(longitude);
        c.setEmergenciaObservacao(observacao);
        c.setEmergenciaResolvida(false);

        final Corrida saved = corridaRepository.save(c);

        // Notifica todos os motoristas próximos (raio de 2km) via WebSocket
        List<Motorista> socorristas = motoristaService.motoristasProximos(latitude, longitude, 20);
        CorridaResponse dto = CorridaResponse.from(saved);
        socorristas.forEach(m -> notificacaoService.notificarNovaCorrida(m.getId(), dto));

        // Alerta específico para a rede de emergência
        notificacaoService.broadcastMotoristas("EMERGENCIA_CRITICA",
                Map.of(
                        "corridaId", corridaId,
                        "lat", latitude,
                        "lng", longitude,
                        "acionadoPor", porPassageiro ? "PASSAGEIRO" : "MOTORISTA"
                ));

        // Notifica o tópico dedicado do admin
        notificacaoService.notificarAtualizacaoCorrida(corridaId, dto);

        System.out.println("[EMERGENCIA] Corrida " + corridaId + " acionada por "
                + (porPassageiro ? "PASSAGEIRO" : "MOTORISTA") + " em (" + latitude + "," + longitude + ")");

        return saved;
    }

    /**
     * Marca a emergência como resolvida (pelo admin ou por um dos intervenientes).
     */
    @Transactional
    public Corrida resolverEmergencia(Long corridaId, String observacao) {
        Corrida c = buscar(corridaId);
        if (c.getStatus() != StatusCorrida.EMERGENCIA_CRITICA) {
            throw new IllegalStateException("Esta corrida não está em estado de emergência.");
        }
        c.setEmergenciaResolvida(true);
        c.setEmergenciaResolvidaEm(LocalDateTime.now());
        c.setEmergenciaObservacao(observacao);

        // Repõe o status para EM_ANDAMENTO se tinha motorista, ou PENDENTE se não
        c.setStatus(c.getMotoristaId() != null ? StatusCorrida.EM_ANDAMENTO : StatusCorrida.PENDENTE);

        Corrida saved = corridaRepository.save(c);
        notificacaoService.notificarAtualizacaoCorrida(saved.getId(), CorridaResponse.from(saved));
        return saved;
    }


    private CorridaResponse toResponseComMotorista(Corrida c) {
        CorridaResponse base = CorridaResponse.from(c);
        if (c.getMotoristaId() == null) return base;

        try {
            var m = motoristaService.obterPorId(c.getMotoristaId());
            if (m == null) return base;
            return new CorridaResponse(
                base.id(), base.passageiroId(), base.motoristaId(),
                base.origemLat(), base.origemLng(), base.destinoLat(), base.destinoLng(),
                base.origemEndereco(), base.destinoEndereco(),
                base.valorOferecido(), base.valorOriginal(), base.valorFinal(),
                base.modoUrgente(), base.bagagem(), base.tipoVeiculo(),
                base.status(), base.pinValidacao(), base.criadoEm(),
                base.aceitoEm(), base.inicioEm(), base.fimEm(),
                base.motivoCancelamento(), base.taxaCancelamento(),
                base.taxaPendente(), base.canceladoEm(), base.canceladoPor(),
                base.avaliacaoPassageiro(), base.avaliacaoMotorista(),
                base.comentarioPassageiro(), base.comentarioMotorista(),
                base.avaliadoEmPassageiro(), base.avaliadoEmMotorista(),
                m.getNome(), m.getAvaliacaoMedia() != null ? m.getAvaliacaoMedia().doubleValue() : null,
                m.getTipoVeiculo().name(), m.getNumeroMatricula(),
                base.emergenciaAcionadaEm(), base.emergenciaAcionadaPor(),
                base.emergenciaLat(), base.emergenciaLng(),
                base.audioEmergenciaUrl(), base.emergenciaResolvida(),
                base.emergenciaResolvidaEm(), base.emergenciaObservacao(),
                base.tokenPartilha()
            );
        } catch (Exception e) {
            return base;
        }
    }

    private Point criarPonto(double latitude, double longitude) {
        Point p = GEOMETRY_FACTORY.createPoint(new Coordinate(longitude, latitude));
        p.setSRID(4326);
        return p;
    }

    private String gerarPin() {
        return String.format("%04d", RANDOM.nextInt(10000));
    }
}
