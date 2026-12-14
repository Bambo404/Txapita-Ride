package mz.txapita.ride.controller;

import mz.txapita.ride.entity.PagamentoAssinatura;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.repository.PagamentoAssinaturaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/pagamentos")
public class AdminPagamentosController {

    private final PagamentoAssinaturaRepository pagamentoRepository;
    private final MotoristaRepository motoristaRepository;

    public AdminPagamentosController(PagamentoAssinaturaRepository pagamentoRepository,
                                      MotoristaRepository motoristaRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.motoristaRepository = motoristaRepository;
    }

    @GetMapping("/pendentes")
    public ResponseEntity<?> pendentes() {
        var lista = pagamentoRepository.findByStatusOrderByCriadoEmDesc("PENDENTE_APROVACAO");
        return ResponseEntity.ok(lista.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            String nomeMotorista = motoristaRepository.findById(p.getMotoristaId())
                    .map(m -> m.getNome()).orElse("Desconhecido");
            String telefone = motoristaRepository.findById(p.getMotoristaId())
                    .map(m -> m.getTelefone()).orElse("");

            item.put("id", p.getId());
            item.put("motoristaId", p.getMotoristaId());
            item.put("motoristaNome", nomeMotorista);
            item.put("motoristaTelefone", telefone);
            item.put("tipoPlano", p.getTipoPlano().name());
            item.put("valorMeticais", p.getValorMeticais());
            item.put("metodoPagamento", p.getMetodoPagamento());
            item.put("numeroPagador", p.getNumeroPagador());
            item.put("referenciaTransacao", p.getReferenciaTransacao() != null ? p.getReferenciaTransacao() : "");
            item.put("status", p.getStatus());
            item.put("confirmadoEm", p.getConfirmadoEm());

            return item;
        }).toList());
    }
}
