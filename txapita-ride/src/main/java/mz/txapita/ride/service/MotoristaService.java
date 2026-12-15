package mz.txapita.ride.service;

import mz.txapita.ride.dto.RegisterMotoristaRequest;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.repository.MotoristaRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class MotoristaService {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private final MotoristaRepository motoristaRepository;
    private final PasswordEncoder passwordEncoder;
    private final AssinaturaService assinaturaService;

    public MotoristaService(MotoristaRepository motoristaRepository, PasswordEncoder passwordEncoder, AssinaturaService assinaturaService) {
        this.motoristaRepository = motoristaRepository;
        this.passwordEncoder = passwordEncoder;
        this.assinaturaService = assinaturaService;
    }

    @Transactional
    public Motorista registar(RegisterMotoristaRequest req) {
        if (motoristaRepository.findByTelefone(req.telefone()).isPresent()) {
            throw new IllegalArgumentException("Telefone já registado.");
        }
        if (motoristaRepository.findByNumeroBi(req.numeroBi()).isPresent()) {
            throw new IllegalArgumentException("BI já registado.");
        }
        if (motoristaRepository.findByNumeroMatricula(req.numeroMatricula()).isPresent()) {
            throw new IllegalArgumentException("Matrícula já registada.");
        }

        Long indicadoPorId = null;
        if (req.codigoIndicacaoUsado() != null && !req.codigoIndicacaoUsado().isBlank()) {
            indicadoPorId = motoristaRepository
                    .findAll().stream()
                    .filter(m -> req.codigoIndicacaoUsado().equalsIgnoreCase(m.getCodigoIndicacao()))
                    .map(Motorista::getId)
                    .findFirst()
                    .orElse(null);
        }

        Motorista m = Motorista.builder()
                .nome(req.nome())
                .telefone(req.telefone())
                .email(req.email())
                .senhaHash(passwordEncoder.encode(req.senha()))
                .numeroBi(req.numeroBi())
                .numeroCarta(req.numeroCarta())
                .numeroMatricula(req.numeroMatricula())
                .tipoVeiculo(req.tipoVeiculo())
                .status(StatusMotorista.PENDENTE)
                .online(false)
                .codigoIndicacao(gerarCodigoIndicacao(req.nome()))
                .indicadoPorId(indicadoPorId)
                .build();

        return motoristaRepository.save(m);
    }

    /**
     * Motorista fica Online e envia as coordenadas GPS iniciais.
     */
    @Transactional
    public Motorista ficarOnline(Long motoristaId, double latitude, double longitude) {
        Motorista m = validarPodeReceberCorridas(motoristaId);

        // Se a suspensão já expirou, limpa
        if (m.getSuspensoAte() != null) {
            m.setSuspensoAte(null);
            m.setMotivoSuspensao(null);
        }

        m.setOnline(true);
        m.setLocalizacao(criarPonto(latitude, longitude));
        m.setUltimaAtualizacaoGps(LocalDateTime.now());
        return motoristaRepository.save(m);
    }

    /**
     * Garante que o motorista está APROVADO, sem suspensão ativa e com plano ativo.
     */
    public Motorista validarPodeReceberCorridas(Long motoristaId) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));
        if (m.getStatus() != StatusMotorista.APROVADO) {
            throw new IllegalStateException("Apenas motoristas APROVADOS podem receber corridas.");
        }

        // Verifica suspensão ativa
        if (m.getSuspensoAte() != null && LocalDateTime.now().isBefore(m.getSuspensoAte())) {
            throw new IllegalStateException("Conta suspensa até " + m.getSuspensoAte()
                    + ". Motivo: " + m.getMotivoSuspensao());
        }

        // 🔒 Verifica se tem plano ativo
        var estadoPlano = assinaturaService.obterEstadoPlano(motoristaId);
        if (!Boolean.TRUE.equals(estadoPlano.temPlanoAtivo())) {
            throw new IllegalStateException("Sem plano ativo. Escolhe um plano para começar a receber pedidos.");
        }
        return m;
    }

    @Transactional
    public Motorista ficarOffline(Long motoristaId) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));
        m.setOnline(false);
        return motoristaRepository.save(m);
    }

    @Transactional
    public void atualizarLocalizacao(Long motoristaId, double latitude, double longitude) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));
        m.setLocalizacao(criarPonto(latitude, longitude));
        m.setUltimaAtualizacaoGps(LocalDateTime.now());
        motoristaRepository.save(m);
    }

    /**
     * Recalcula a média de avaliação do motorista com base numa nova nota.
     * Usa a fórmula: novaMedia = (mediaAntiga * totalViagens + novaNota) / (totalViagens + 1)
     * e incrementa o totalViagens.
     */
    @Transactional
    public void atualizarMedia(Long motoristaId, int novaNota) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));

        int totalAnterior = m.getTotalViagens() != null ? m.getTotalViagens() : 0;
        BigDecimal mediaAnterior = m.getAvaliacaoMedia() != null ? m.getAvaliacaoMedia() : new BigDecimal("5.00");

        BigDecimal somaAnterior = mediaAnterior.multiply(BigDecimal.valueOf(totalAnterior));
        BigDecimal novaMedia = somaAnterior.add(BigDecimal.valueOf(novaNota))
                .divide(BigDecimal.valueOf(totalAnterior + 1), 2, java.math.RoundingMode.HALF_UP);

        m.setAvaliacaoMedia(novaMedia);
        m.setTotalViagens(totalAnterior + 1);
        motoristaRepository.save(m);
    }

    /**
     * Verifica se o motorista está suspenso por cancelamentos abusivos (RN.6).
     * Se o prazo já passou, remove a suspensão automaticamente.
     */
    @Transactional
    public boolean estaSuspenso(Long motoristaId) {
        Motorista m = motoristaRepository.findById(motoristaId).orElse(null);
        if (m == null) return false;
        if (m.getSuspensoAte() == null) return false;
        if (LocalDateTime.now().isAfter(m.getSuspensoAte())) {
            // Suspensão expirou, limpa
            m.setSuspensoAte(null);
            m.setMotivoSuspensao(null);
            motoristaRepository.save(m);
            return false;
        }
        return true;
    }

    /**
     * Regista um cancelamento injustificado do motorista.
     * Aplica reset diário e suspende após 3 cancelamentos.
     *
     * Devolve o motorista atualizado (com possível suspensão).
     */
    @Transactional
    public Motorista registarCancelamento(Long motoristaId) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista não encontrado."));

        // Reset diário automático
        java.time.LocalDate hoje = java.time.LocalDate.now();
        if (m.getDataUltimoResetCancelamentos() == null ||
            !hoje.equals(m.getDataUltimoResetCancelamentos())) {
            m.setCancelamentosHoje(0);
            m.setDataUltimoResetCancelamentos(hoje);
        }

        int novosCancelamentos = (m.getCancelamentosHoje() != null ? m.getCancelamentosHoje() : 0) + 1;
        m.setCancelamentosHoje(novosCancelamentos);

        // Limite: 3 cancelamentos -> suspensão de 1h
        if (novosCancelamentos >= 3) {
            m.setSuspensoAte(LocalDateTime.now().plusHours(1));
            m.setMotivoSuspensao("Suspensão automática: " + novosCancelamentos + " cancelamentos num dia");
            m.setOnline(false);
        }

        return motoristaRepository.save(m);
    }

    /**
     * Reset diário do contador (chamado por scheduler à meia-noite).
     */
    @Transactional
    public void resetarContadoresCancelamento() {
        java.time.LocalDate hoje = java.time.LocalDate.now();
        List<Motorista> todos = motoristaRepository.findAll();
        for (Motorista m : todos) {
            if (m.getDataUltimoResetCancelamentos() == null ||
                !hoje.equals(m.getDataUltimoResetCancelamentos())) {
                m.setCancelamentosHoje(0);
                m.setDataUltimoResetCancelamentos(hoje);
            }
        }
        motoristaRepository.saveAll(todos);
    }

    /**
     * Regista o URL de um documento/foto do motorista.
     * tipo: BI | CARTA | LIVRETE | VEICULO | SELFIE_BI
     */
    @Transactional
    public Motorista registarDocumento(Long motoristaId, String tipo, String url) {
        Motorista m = motoristaRepository.findById(motoristaId)
                .orElseThrow(() -> new IllegalArgumentException("Motorista nao encontrado."));

        switch (tipo.toUpperCase()) {
            case "BI" -> m.setFotoBi(url);
            case "CARTA" -> m.setFotoCarta(url);
            case "LIVRETE" -> m.setFotoLivrete(url);
            case "VEICULO" -> m.setFotoVeiculo(url);
            case "SELFIE_BI" -> m.setFotoSelfieBi(url);
            default -> throw new IllegalArgumentException("Tipo invalido: " + tipo);
        }

        boolean completo = m.getFotoBi() != null
                && m.getFotoCarta() != null
                && m.getFotoLivrete() != null
                && m.getFotoVeiculo() != null
                && m.getFotoSelfieBi() != null;

        m.setDocumentosCompletos(completo);
        if (completo && m.getDocumentosSubmetidosEm() == null) {
            m.setDocumentosSubmetidosEm(LocalDateTime.now());
        }

        return motoristaRepository.save(m);
    }

    public Motorista obterPorId(Long id) {
        return motoristaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Motorista nao encontrado."));
    }

    public List<Motorista> motoristasProximos(double latitude, double longitude, int limite) {
        return motoristaRepository.findMotoristasProximosSemTipo(longitude, latitude, limite);
    }

    /**
     * Variante com filtro de tipo de veículo.
     * Se tipo for null, cai no fallback sem filtro.
     */
    public List<Motorista> motoristasProximos(double latitude, double longitude,
                                              mz.txapita.ride.entity.TipoVeiculo tipo, int limite) {
        System.out.println("[SERVICE] === A PROCURAR ===");
        System.out.println("[SERVICE] latitude recebida: " + latitude);
        System.out.println("[SERVICE] longitude recebida: " + longitude);
        System.out.println("[SERVICE] limite: " + limite);

        // Busca motoristas proximos SEM filtro de tipo (evita bug de binding do Hibernate)
        List<Motorista> candidatos = motoristaRepository.findMotoristasProximosSemTipo(
                longitude, latitude, limite * 5);

        System.out.println("[SERVICE] Candidatos proximos: " + candidatos.size());

        // Filtro por tipo em Java
        if (tipo != null) {
            candidatos = candidatos.stream()
                .filter(m -> m.getTipoVeiculo() == tipo)
                .limit(limite)
                .collect(java.util.stream.Collectors.toList());
            System.out.println("[SERVICE] Depois do filtro tipo=" + tipo + ": " + candidatos.size());
        } else {
            candidatos = candidatos.stream().limit(limite).collect(java.util.stream.Collectors.toList());
        }

        return candidatos;
    }

    private Point criarPonto(double latitude, double longitude) {
        Point p = GEOMETRY_FACTORY.createPoint(new Coordinate(longitude, latitude));
        p.setSRID(4326);
        return p;
    }

    private String gerarCodigoIndicacao(String nome) {
        String prefixo = nome.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (prefixo.length() > 6) prefixo = prefixo.substring(0, 6);
        String sufixo = UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.ROOT);
        return "TX-" + prefixo + sufixo;
    }
}
