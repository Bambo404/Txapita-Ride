package mz.txapita.ride.controller;

import mz.txapita.ride.dto.PagamentoResponse;
import mz.txapita.ride.service.AssinaturaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller do painel de administração.
 * Autenticação via JWT com papel ADMIN.
 */
@RestController
@RequestMapping("/api/admin/assinaturas")
public class AdminAssinaturaController {

    private final AssinaturaService assinaturaService;

    public AdminAssinaturaController(AssinaturaService assinaturaService) {
        this.assinaturaService = assinaturaService;
    }

    /**
     * Lista todos os pagamentos pendentes de aprovação.
     */
    @GetMapping("/pendentes")
    public ResponseEntity<?> pendentes() {
        List<PagamentoResponse> lista = assinaturaService.pendentesAprovacao();
        return ResponseEntity.ok(lista);
    }

    /**
     * Aprova um pagamento — cria a assinatura de 30 dias.
     */
    @PostMapping("/{pagamentoId}/aprovar")
    public ResponseEntity<?> aprovar(@PathVariable Long pagamentoId,
                                     @RequestBody(required = false) Map<String, String> body) {
        try {
            String obs = body != null ? body.getOrDefault("observacao", null) : null;
            return ResponseEntity.ok(assinaturaService.aprovar(pagamentoId, obs));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Rejeita um pagamento.
     */
    @PostMapping("/{pagamentoId}/rejeitar")
    public ResponseEntity<?> rejeitar(@PathVariable Long pagamentoId,
                                      @RequestBody(required = false) Map<String, String> body) {
        try {
            String motivo = body != null ? body.getOrDefault("motivo", "Sem motivo indicado") : "Sem motivo indicado";
            return ResponseEntity.ok(assinaturaService.rejeitar(pagamentoId, motivo));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
