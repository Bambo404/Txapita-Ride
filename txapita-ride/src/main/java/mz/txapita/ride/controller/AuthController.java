package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.*;
import mz.txapita.ride.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/motorista")
    public ResponseEntity<?> registarMotorista(@Valid @RequestBody RegisterMotoristaRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.registarMotorista(req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/register/passageiro")
    public ResponseEntity<?> registarPassageiro(@Valid @RequestBody RegisterPassageiroRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.registarPassageiro(req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> renovar(@Valid @RequestBody RefreshTokenRequest req) {
        try {
            return ResponseEntity.ok(authService.renovar(req.refreshToken()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            return ResponseEntity.ok(authService.login(req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", e.getMessage()));
        }
    }
}
