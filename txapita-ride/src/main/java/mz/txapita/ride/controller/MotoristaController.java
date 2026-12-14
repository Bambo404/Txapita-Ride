package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.AtualizarLocalizacaoRequest;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.service.MotoristaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/motorista")
public class MotoristaController {

    private final MotoristaService motoristaService;

    public MotoristaController(MotoristaService motoristaService) {
        this.motoristaService = motoristaService;
    }

    @PostMapping("/online")
    public ResponseEntity<?> ficarOnline(Authentication auth,
                                         @Valid @RequestBody AtualizarLocalizacaoRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            Motorista m = motoristaService.ficarOnline(motoristaId, req.latitude(), req.longitude());
            return ResponseEntity.ok(Map.of(
                    "status", "ONLINE",
                    "motoristaId", m.getId(),
                    "lat", req.latitude(),
                    "lng", req.longitude()
            ));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/offline")
    public ResponseEntity<?> ficarOffline(Authentication auth) {
        Long motoristaId = (Long) auth.getPrincipal();
        motoristaService.ficarOffline(motoristaId);
        return ResponseEntity.ok(Map.of("status", "OFFLINE"));
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<?> heartbeat(Authentication auth,
                                       @Valid @RequestBody AtualizarLocalizacaoRequest req) {
        Long motoristaId = (Long) auth.getPrincipal();
        motoristaService.atualizarLocalizacao(motoristaId, req.latitude(), req.longitude());
        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    /**
     * Endpoint de teste: ver motoristas próximos num raio.
     * (Será substituído por lógica interna do despacho em breve.)
     */
    @GetMapping("/proximos")
    public ResponseEntity<?> proximos(@RequestParam double lat,
                                      @RequestParam double lng,
                                      @RequestParam(defaultValue = "5") int limite) {
        var lista = motoristaService.motoristasProximos(lat, lng, limite)
                .stream()
                .map(m -> Map.of(
                        "id", m.getId(),
                        "nome", m.getNome(),
                        "tipoVeiculo", m.getTipoVeiculo().name(),
                        "lat", m.getLocalizacao() != null ? m.getLocalizacao().getY() : 0,
                        "lng", m.getLocalizacao() != null ? m.getLocalizacao().getX() : 0
                ))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
