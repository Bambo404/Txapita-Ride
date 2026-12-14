package mz.txapita.ride.controller;

import mz.txapita.ride.repository.MotoristaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Endpoint de saúde - confirma que a app e a BD estão a funcionar.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final MotoristaRepository motoristaRepository;

    public HealthController(MotoristaRepository motoristaRepository) {
        this.motoristaRepository = motoristaRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        long totalMotoristas = motoristaRepository.count();
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "app", "Txapita Ride",
                "versao", "0.0.1",
                "timestamp", LocalDateTime.now().toString(),
                "totalMotoristas", totalMotoristas
        ));
    }
}
