package mz.txapita.ride.controller;

import mz.txapita.ride.dto.PlanoResponse;
import mz.txapita.ride.service.PlanoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Endpoint de administração de planos.
 * Autenticação via JWT com papel ADMIN.
 */
@RestController
@RequestMapping("/api/admin/planos")
public class AdminPlanoController {

    private final PlanoService planoService;

    public AdminPlanoController(PlanoService planoService) {
        this.planoService = planoService;
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(planoService.listarAtivos());
    }

    /**
     * Atualiza o preço de um plano.
     * Body: { "precoMeticais": 150.00 }
     */
    @PutMapping("/{planoId}/preco")
    public ResponseEntity<?> atualizarPreco(
            @PathVariable Long planoId,
            @RequestBody Map<String, Object> body) {
        try {
            BigDecimal novoPreco = new BigDecimal(body.get("precoMeticais").toString());
            return ResponseEntity.ok(planoService.atualizarPreco(planoId, novoPreco));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Ativa/desativa um plano.
     */
    @PutMapping("/{planoId}/toggle-ativo")
    public ResponseEntity<?> toggleAtivo(
            @PathVariable Long planoId) {
        return ResponseEntity.ok(planoService.toggleAtivo(planoId));
    }
}
