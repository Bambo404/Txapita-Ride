package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.AceitarCorridaRequest;
import mz.txapita.ride.dto.CorridaResponse;
import mz.txapita.ride.dto.SolicitarCorridaRequest;
import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.service.CorridaAcesso;
import mz.txapita.ride.service.CorridaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/corridas")
public class CorridaController {

    private final CorridaService corridaService;

    public CorridaController(CorridaService corridaService) {
        this.corridaService = corridaService;
    }

    @PostMapping("/solicitar")
    public ResponseEntity<?> solicitar(Authentication auth,
                                       @Valid @RequestBody SolicitarCorridaRequest req) {
        try {
            Long passageiroId = (Long) auth.getPrincipal();
            Corrida c = corridaService.solicitar(passageiroId, req);
            return ResponseEntity.status(HttpStatus.CREATED).body(CorridaResponse.from(c, true));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/aceitar")
    public ResponseEntity<?> aceitar(Authentication auth, @PathVariable Long id) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            Corrida c = corridaService.aceitar(id, motoristaId);
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/contrapropor")
    public ResponseEntity<?> contrapropor(Authentication auth,
                                          @PathVariable Long id,
                                          @RequestBody AceitarCorridaRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            Corrida c = corridaService.contrapropor(id, motoristaId, req.contraproposta());
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * NOVO: Passageiro aceita a contraproposta do motorista.
     */
    @PostMapping("/{id}/aceitar-contraproposta")
    public ResponseEntity<?> aceitarContraproposta(Authentication auth, @PathVariable Long id) {
        try {
            Long passageiroId = (Long) auth.getPrincipal();
            Corrida c = corridaService.aceitarContraproposta(id, passageiroId);
            return ResponseEntity.ok(CorridaResponse.from(c, true));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * NOVO: Passageiro rejeita a contraproposta do motorista.
     */
    @PostMapping("/{id}/rejeitar-contraproposta")
    public ResponseEntity<?> rejeitarContraproposta(Authentication auth, @PathVariable Long id) {
        try {
            Long passageiroId = (Long) auth.getPrincipal();
            Corrida c = corridaService.rejeitarContraproposta(id, passageiroId);
            return ResponseEntity.ok(CorridaResponse.from(c, true));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/iniciar")
    public ResponseEntity<?> iniciar(Authentication auth,
                                     @PathVariable Long id,
                                     @RequestBody Map<String, String> body) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            String pin = body.get("pin");
            Corrida c = corridaService.iniciar(id, motoristaId, pin);
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizar(Authentication auth,
                                       @PathVariable Long id,
                                       @RequestBody(required = false) Map<String, Object> body) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            BigDecimal valorFinal = null;
            if (body != null && body.get("valorFinal") != null) {
                valorFinal = new BigDecimal(body.get("valorFinal").toString());
            }
            Corrida c = corridaService.finalizar(id, motoristaId, valorFinal);
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(Authentication auth,
                                      @PathVariable Long id,
                                      @RequestParam(defaultValue = "true") boolean porPassageiro,
                                      @RequestBody(required = false) mz.txapita.ride.dto.CancelarCorridaRequest body) {
        try {
            Long utilizadorId = (Long) auth.getPrincipal();
            String motivo = body != null ? body.motivo() : null;
            Corrida c = corridaService.cancelar(id, utilizadorId, porPassageiro, motivo);
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Passageiro avalia o motorista.
     */
    @PostMapping("/{id}/avaliar-motorista")
    public ResponseEntity<?> avaliarMotorista(Authentication auth,
                                              @PathVariable Long id,
                                              @Valid @RequestBody mz.txapita.ride.dto.AvaliarCorridaRequest req) {
        try {
            Long passageiroId = (Long) auth.getPrincipal();
            Corrida c = corridaService.avaliarMotorista(id, passageiroId, req.nota(), req.comentario());
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Motorista avalia o passageiro.
     */
    @PostMapping("/{id}/avaliar-passageiro")
    public ResponseEntity<?> avaliarPassageiro(Authentication auth,
                                               @PathVariable Long id,
                                               @Valid @RequestBody mz.txapita.ride.dto.AvaliarCorridaRequest req) {
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            Corrida c = corridaService.avaliarPassageiro(id, motoristaId, req.nota(), req.comentario());
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Aciona o Botão de Pânico.
     * Passageiro por defeito; motorista com ?porPassageiro=false
     */
    @PostMapping("/{id}/panico")
    public ResponseEntity<?> acionarPanico(Authentication auth,
                                           @PathVariable Long id,
                                           @RequestParam(defaultValue = "true") boolean porPassageiro,
                                           @Valid @RequestBody mz.txapita.ride.dto.AcionarEmergenciaRequest req) {
        try {
            Long utilizadorId = (Long) auth.getPrincipal();
            Corrida c = corridaService.acionarEmergencia(id, utilizadorId, porPassageiro,
                    req.latitude(), req.longitude(), req.observacao());
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Resolve uma emergência (normalmente usado pelo admin ou após confirmação).
     */
    @PostMapping("/{id}/resolver-emergencia")
    public ResponseEntity<?> resolverEmergencia(@PathVariable Long id,
                                                @RequestBody(required = false) Map<String, String> body) {
        try {
            String obs = body != null ? body.getOrDefault("observacao", "Resolvido") : "Resolvido";
            Corrida c = corridaService.resolverEmergencia(id, obs);
            return ResponseEntity.ok(CorridaResponse.from(c));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(Authentication auth, @PathVariable Long id) {
        try {
            Corrida c = corridaService.buscar(id);
            Long utilizadorId = (Long) auth.getPrincipal();
            String tipo = tipo(auth);
            if (!CorridaAcesso.podeVer(c, utilizadorId, tipo)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("erro", "Sem acesso a esta corrida."));
            }
            return ResponseEntity.ok(CorridaResponse.from(c,
                    CorridaAcesso.veDadosPrivados(c, utilizadorId, tipo)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    private static String tipo(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse(null);
    }
}
