package mz.txapita.ride.controller;

import mz.txapita.ride.service.ClimaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/clima")
public class AdminClimaController {

    private final ClimaService climaService;

    public AdminClimaController(ClimaService climaService) {
        this.climaService = climaService;
    }

    @GetMapping("/estado")
    public ResponseEntity<?> estado() {
        return ResponseEntity.ok(climaService.obterEstadoClima());
    }

    /**
     * Ativa "Está a chover" manualmente por X horas.
     * Body: { "horas": 2 }
     */
    @PostMapping("/ativar-manual")
    public ResponseEntity<?> ativarManual(@RequestBody Map<String, Object> body) {
        int horas = body.containsKey("horas") ? Integer.parseInt(body.get("horas").toString()) : 2;
        climaService.ativarChuvaManual(horas);

        return ResponseEntity.ok(Map.of("ok", true, "horas", horas));
    }

    @PostMapping("/desativar-manual")
    public ResponseEntity<?> desativarManual() {
        climaService.desativarChuvaManual();
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
