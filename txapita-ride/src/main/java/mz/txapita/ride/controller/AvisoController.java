package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.ResponderAvisoRequest;
import mz.txapita.ride.service.AvisoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Avisos recebidos pelo motorista autenticado.
 */
@RestController
@RequestMapping("/api/motorista/avisos")
public class AvisoController {

    private final AvisoService avisoService;

    public AvisoController(AvisoService avisoService) {
        this.avisoService = avisoService;
    }

    @GetMapping
    public ResponseEntity<?> listar(Authentication auth) {
        return ResponseEntity.ok(avisoService.listar((Long) auth.getPrincipal()));
    }

    @GetMapping("/nao-lidos")
    public ResponseEntity<?> naoLidos(Authentication auth) {
        return ResponseEntity.ok(Map.of("total", avisoService.contarNaoLidos((Long) auth.getPrincipal())));
    }

    @PostMapping("/{id}/lido")
    public ResponseEntity<?> marcarLido(Authentication auth, @PathVariable Long id) {
        try {
            return ResponseEntity.ok(avisoService.marcarLido((Long) auth.getPrincipal(), id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/responder")
    public ResponseEntity<?> responder(Authentication auth,
                                       @PathVariable Long id,
                                       @Valid @RequestBody ResponderAvisoRequest req) {
        try {
            return ResponseEntity.ok(avisoService.responder(
                    (Long) auth.getPrincipal(), id, req.confirmar(), req.resposta()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
