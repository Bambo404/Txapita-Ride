package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.EstimativaRequest;
import mz.txapita.ride.service.EstimativaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/estimativa")
public class EstimativaController {

    private final EstimativaService estimativaService;

    public EstimativaController(EstimativaService estimativaService) {
        this.estimativaService = estimativaService;
    }

    /**
     * Calcula a estimativa de preço para um pedido.
     * Devolve o intervalo normal E o intervalo com chuva.
     */
    @PostMapping
    public ResponseEntity<?> estimar(@Valid @RequestBody EstimativaRequest req) {
        try {
            return ResponseEntity.ok(estimativaService.estimar(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
