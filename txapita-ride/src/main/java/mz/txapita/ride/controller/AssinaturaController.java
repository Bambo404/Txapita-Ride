package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.ComprarAssinaturaRequest;
import mz.txapita.ride.dto.EstadoPlanoResponse;
import mz.txapita.ride.dto.ConfirmarPagamentoRequest;
import mz.txapita.ride.dto.PagamentoResponse;
import mz.txapita.ride.service.AssinaturaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assinaturas")
public class AssinaturaController {

    private final AssinaturaService assinaturaService;

    @Value("${app.pagamento.mpesa-numero}")
    private String mpesaNumero;

    @Value("${app.pagamento.emola-numero}")
    private String emolaNumero;

    public AssinaturaController(AssinaturaService assinaturaService) {
        this.assinaturaService = assinaturaService;
    }

    /**
     * Devolve os dados de pagamento M-Pesa/e-Mola que o motorista deve usar.
     */
    @GetMapping("/dados-pagamento")
    public ResponseEntity<?> dadosPagamento() {
        return ResponseEntity.ok(Map.of(
                "mpesa", mpesaNumero,
                "emola", emolaNumero,
                "instrucoes", "Faz o pagamento via M-Pesa/e-Mola para o número correspondente. Depois clica em 'Já paguei' e insere o ID da transação."
        ));
    }

    /**
     * Motorista pede para comprar um plano. Cria um pagamento pendente.
     */
    @PostMapping("/comprar")
    public ResponseEntity<?> comprar(Authentication auth,
                                     @Valid @RequestBody ComprarAssinaturaRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(assinaturaService.comprar(motoristaId, req));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Motorista confirma que já pagou, enviando a referência M-Pesa/e-Mola.
     */
    @PostMapping("/{pagamentoId}/confirmar")
    public ResponseEntity<?> confirmar(Authentication auth,
                                       @PathVariable Long pagamentoId,
                                       @Valid @RequestBody ConfirmarPagamentoRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            return ResponseEntity.ok(assinaturaService.confirmar(pagamentoId, motoristaId, req.referenciaTransacao()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Histórico de pagamentos do motorista.
     */
    @GetMapping("/historico")
    public ResponseEntity<List<PagamentoResponse>> historico(Authentication auth) {
        Long motoristaId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(assinaturaService.historicoMotorista(motoristaId));
    }

    /**
     * Estado do plano atual do motorista.
     * Se não tiver plano ativo, o motorista NÃO pode ficar online.
     */
    @GetMapping("/estado")
    public ResponseEntity<?> estado(Authentication auth) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            return ResponseEntity.ok(assinaturaService.obterEstadoPlano(motoristaId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

}
