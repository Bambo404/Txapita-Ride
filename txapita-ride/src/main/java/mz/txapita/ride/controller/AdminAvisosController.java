package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.AvisoResponse;
import mz.txapita.ride.dto.EnviarAvisoMassaRequest;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.service.AvisoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Avisos em massa (o mesmo aviso para um grupo de motoristas).
 */
@RestController
@RequestMapping("/api/admin/avisos")
public class AdminAvisosController {

    private final AvisoService avisoService;
    private final MotoristaRepository motoristaRepository;

    public AdminAvisosController(AvisoService avisoService, MotoristaRepository motoristaRepository) {
        this.avisoService = avisoService;
        this.motoristaRepository = motoristaRepository;
    }

    @PostMapping("/massa")
    public ResponseEntity<?> enviarMassa(Authentication auth, @Valid @RequestBody EnviarAvisoMassaRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(avisoService.enviarMassa((Long) auth.getPrincipal(), req.destino(), req.aviso()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/lotes")
    public ResponseEntity<?> lotes() {
        return ResponseEntity.ok(avisoService.resumirLotes());
    }

    /**
     * Estado e resposta de cada motorista num envio em massa.
     */
    @GetMapping("/lotes/{loteId}")
    public ResponseEntity<?> lote(@PathVariable String loteId) {
        List<AvisoResponse> avisos = avisoService.listarLote(loteId);
        if (avisos.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Map<Long, String> nomes = motoristaRepository
                .findAllById(avisos.stream().map(AvisoResponse::motoristaId).toList())
                .stream().collect(Collectors.toMap(Motorista::getId, Motorista::getNome));
        return ResponseEntity.ok(avisos.stream().map(a -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("aviso", a);
            item.put("nomeMotorista", nomes.getOrDefault(a.motoristaId(), "#" + a.motoristaId()));
            return item;
        }).toList());
    }
}
