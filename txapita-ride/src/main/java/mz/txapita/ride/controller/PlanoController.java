package mz.txapita.ride.controller;

import mz.txapita.ride.dto.PlanoResponse;
import mz.txapita.ride.service.PlanoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoint público para listar planos disponíveis.
 */
@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final PlanoService planoService;

    public PlanoController(PlanoService planoService) {
        this.planoService = planoService;
    }

    /**
     * Lista todos os planos ativos com poupança calculada.
     */
    @GetMapping
    public ResponseEntity<List<PlanoResponse>> listar() {
        return ResponseEntity.ok(planoService.listarAtivos());
    }
}
