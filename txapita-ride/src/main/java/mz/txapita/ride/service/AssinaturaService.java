package mz.txapita.ride.service;

import mz.txapita.ride.dto.ComprarAssinaturaRequest;
import mz.txapita.ride.dto.EstadoPlanoResponse;
import mz.txapita.ride.dto.PagamentoResponse;
import mz.txapita.ride.entity.Assinatura;
import mz.txapita.ride.entity.PagamentoAssinatura;
import mz.txapita.ride.entity.TipoPlano;
import mz.txapita.ride.repository.AssinaturaRepository;
import mz.txapita.ride.repository.PlanoRepository;
import mz.txapita.ride.repository.PagamentoAssinaturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssinaturaService {

    private final PagamentoAssinaturaRepository pagamentoRepository;
    private final AssinaturaRepository assinaturaRepository;
    private final PlanoRepository planoRepository;

    public AssinaturaService(PagamentoAssinaturaRepository pagamentoRepository,
                             AssinaturaRepository assinaturaRepository,
                             PlanoRepository planoRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.assinaturaRepository = assinaturaRepository;
        this.planoRepository = planoRepository;
    }

    /**
     * Motorista pede para comprar um plano.
     * Cria um pagamento em estado PENDENTE_PAGAMENTO com os dados M-Pesa.
     */
    @Transactional
    public PagamentoResponse comprar(Long motoristaId, ComprarAssinaturaRequest req) {
        BigDecimal valor = valorDoPlano(req.tipoPlano());

        PagamentoAssinatura p = PagamentoAssinatura.builder()
                .motoristaId(motoristaId)
                .tipoPlano(req.tipoPlano())
                .valorMeticais(valor)
                .metodoPagamento(req.metodoPagamento().toUpperCase())
                .numeroPagador(req.numeroPagador())
                .status("PENDENTE_PAGAMENTO")
                .build();

        return PagamentoResponse.from(pagamentoRepository.save(p));
    }

    /**
     * Motorista confirma que já pagou, enviando o ID de transação M-Pesa/e-Mola.
     * Muda o estado para PENDENTE_APROVACAO (à espera do admin).
     */
    @Transactional
    public PagamentoResponse confirmar(Long pagamentoId, Long motoristaId, String referencia) {
        PagamentoAssinatura p = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento não encontrado."));

        if (!p.getMotoristaId().equals(motoristaId)) {
            throw new IllegalStateException("Este pagamento não te pertence.");
        }
        if (!"PENDENTE_PAGAMENTO".equals(p.getStatus())) {
            throw new IllegalStateException("Pagamento já foi confirmado ou processado.");
        }

        p.setReferenciaTransacao(referencia);
        p.setStatus("PENDENTE_APROVACAO");
        p.setConfirmadoEm(LocalDateTime.now());

        return PagamentoResponse.from(pagamentoRepository.save(p));
    }

    /**
     * Admin aprova o pagamento.
     * Cria a assinatura por 30 dias e marca o pagamento como APROVADO.
     */
    @Transactional
    public PagamentoResponse aprovar(Long pagamentoId, String observacao) {
        PagamentoAssinatura p = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento não encontrado."));

        if (!"PENDENTE_APROVACAO".equals(p.getStatus())) {
            throw new IllegalStateException("Pagamento não está pendente de aprovação.");
        }

        // Expira qualquer assinatura ativa anterior deste motorista
        List<Assinatura> ativas = assinaturaRepository.findByMotoristaId(p.getMotoristaId());
        for (Assinatura a : ativas) {
            if (Boolean.TRUE.equals(a.getAtivo())) {
                a.setAtivo(false);
            }
        }
        assinaturaRepository.saveAll(ativas);

        // Cria a nova assinatura (30 dias)
        Assinatura nova = Assinatura.builder()
                .motoristaId(p.getMotoristaId())
                .tipoPlano(p.getTipoPlano())
                .raioKm(raioDoPlano(p.getTipoPlano()))
                .dataInicio(LocalDateTime.now())
                .dataExpiracao(LocalDateTime.now().plusDays(30))
                .ativo(true)
                .build();
        nova = assinaturaRepository.save(nova);

        p.setAssinaturaId(nova.getId());
        p.setStatus("APROVADO");
        p.setAprovadoEm(LocalDateTime.now());
        p.setObservacaoAdmin(observacao);

        return PagamentoResponse.from(pagamentoRepository.save(p));
    }

    /**
     * Admin rejeita o pagamento.
     */
    @Transactional
    public PagamentoResponse rejeitar(Long pagamentoId, String motivo) {
        PagamentoAssinatura p = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento não encontrado."));

        if ("APROVADO".equals(p.getStatus()) || "REJEITADO".equals(p.getStatus())) {
            throw new IllegalStateException("Pagamento já foi processado.");
        }

        p.setStatus("REJEITADO");
        p.setObservacaoAdmin(motivo);
        return PagamentoResponse.from(pagamentoRepository.save(p));
    }

    public List<PagamentoResponse> historicoMotorista(Long motoristaId) {
        return pagamentoRepository.findByMotoristaIdOrderByCriadoEmDesc(motoristaId)
                .stream().map(PagamentoResponse::from).toList();
    }

    public List<PagamentoResponse> pendentesAprovacao() {
        return pagamentoRepository.findByStatusOrderByCriadoEmDesc("PENDENTE_APROVACAO")
                .stream().map(PagamentoResponse::from).toList();
    }

    private BigDecimal valorDoPlano(TipoPlano plano) {
        return switch (plano) {
            case CENTRO -> new BigDecimal("500.00");
            case EXPANSAO -> new BigDecimal("1200.00");
            case ILIMITADO_24H -> new BigDecimal("1800.00");
            case FLEX -> new BigDecimal("20.00");
        };
    }

    private int raioDoPlano(TipoPlano plano) {
        return switch (plano) {
            case CENTRO -> 3;
            case EXPANSAO -> 10;
            case ILIMITADO_24H -> 999;   // ilimitado
            case FLEX -> 0;
        };
    }

    /**
     * Devolve o estado do plano atual do motorista.
     * Se não tem assinatura ativa, temPlanoAtivo = false.
     */
    public EstadoPlanoResponse obterEstadoPlano(Long motoristaId) {
        var opt = assinaturaRepository.findAssinaturaAtivaByMotorista(motoristaId);
        if (opt.isEmpty()) {
            return EstadoPlanoResponse.semPlano();
        }
        var a = opt.get();
        long dias = java.time.temporal.ChronoUnit.DAYS.between(
                LocalDateTime.now(), a.getDataExpiracao());

        String mensagem;
        if (dias <= 0) {
            mensagem = "Plano expira hoje!";
        } else if (dias == 1) {
            mensagem = "Plano expira em 1 dia";
        } else if (dias <= 7) {
            mensagem = "Plano expira em " + dias + " dias";
        } else {
            mensagem = "Plano ativo";
        }

        // Se ainda não tem plano_id (assinaturas antigas), usa valores padrão
        Long planoId = a.getPlanoId();
        String planoNome = null;
        String planoCodigo = null;
        Integer raioKm = a.getRaioKm();
        BigDecimal preco = null;

        if (planoId != null) {
            var plano = planoRepository.findById(planoId).orElse(null);
            if (plano != null) {
                planoNome = plano.getNome();
                planoCodigo = plano.getCodigo();
                preco = plano.getPrecoMeticais();
            }
        }

        return new EstadoPlanoResponse(
                true, a.getId(), planoId, planoNome, planoCodigo,
                raioKm, preco, a.getDataExpiracao(), dias, mensagem
        );
    }

}
