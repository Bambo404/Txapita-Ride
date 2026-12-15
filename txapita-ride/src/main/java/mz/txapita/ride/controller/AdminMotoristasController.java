package mz.txapita.ride.controller;

import jakarta.validation.Valid;
import mz.txapita.ride.dto.DocumentosResponse;
import mz.txapita.ride.dto.EnviarAvisoRequest;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.service.AvisoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/motoristas")
public class AdminMotoristasController {

    private final MotoristaRepository motoristaRepository;
    private final AvisoService avisoService;

    public AdminMotoristasController(MotoristaRepository motoristaRepository,
                                     AvisoService avisoService) {
        this.motoristaRepository = motoristaRepository;
        this.avisoService = avisoService;
    }

    /**
     * Lista motoristas com filtro de status (opcional).
     */
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String status) {
        List<Motorista> lista;
        if (status != null && !status.isBlank()) {
            try {
                lista = motoristaRepository.findByStatus(StatusMotorista.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Status inválido."));
            }
        } else {
            lista = motoristaRepository.findAll();
        }

        return ResponseEntity.ok(lista.stream().map(m -> {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("id", m.getId());
            item.put("nome", m.getNome());
            item.put("telefone", m.getTelefone());
            item.put("email", m.getEmail() != null ? m.getEmail() : "");
            item.put("numeroBi", m.getNumeroBi());
            item.put("numeroMatricula", m.getNumeroMatricula());
            item.put("tipoVeiculo", m.getTipoVeiculo().name());
            item.put("status", m.getStatus().name());
            item.put("online", m.getOnline());
            item.put("avaliacaoMedia", m.getAvaliacaoMedia());
            item.put("documentosCompletos", m.getDocumentosCompletos());
            item.put("criadoEm", m.getCriadoEm());
            return item;
        }).toList());
    }

    /**
     * Aprova motorista.
     */
    @PostMapping("/{id}/aprovar")
    public ResponseEntity<?> aprovar(@PathVariable Long id) {
        return motoristaRepository.findById(id)
                .map(m -> {
                    if (!Boolean.TRUE.equals(m.getDocumentosCompletos())) {
                        return ResponseEntity.badRequest().body(Map.of("erro",
                                "O motorista ainda não enviou todos os documentos."));
                    }
                    m.setStatus(StatusMotorista.APROVADO);
                    motoristaRepository.save(m);
                    return ResponseEntity.ok(Map.<String, Object>of("status", "APROVADO"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Rejeita motorista.
     */
    @PostMapping("/{id}/rejeitar")
    public ResponseEntity<?> rejeitar(@PathVariable Long id) {
        return motoristaRepository.findById(id)
                .map(m -> {
                    m.setStatus(StatusMotorista.REJEITADO);
                    motoristaRepository.save(m);
                    return ResponseEntity.ok(Map.of("status", "REJEITADO"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Bane motorista.
     */
    @PostMapping("/{id}/banir")
    public ResponseEntity<?> banir(@PathVariable Long id) {
        return motoristaRepository.findById(id)
                .map(m -> {
                    m.setStatus(StatusMotorista.BANIDO);
                    m.setOnline(false);
                    motoristaRepository.save(m);
                    return ResponseEntity.ok(Map.of("status", "BANIDO"));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Documentos submetidos pelo motorista (URLs servidos em /uploads, só com token).
     */
    @GetMapping("/{id}/documentos")
    public ResponseEntity<?> documentos(@PathVariable Long id) {
        return motoristaRepository.findById(id)
                .<ResponseEntity<?>>map(m -> ResponseEntity.ok(DocumentosResponse.from(m)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/avisos")
    public ResponseEntity<?> avisos(@PathVariable Long id) {
        if (!motoristaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(avisoService.listar(id));
    }

    @PostMapping("/{id}/avisos")
    public ResponseEntity<?> enviarAviso(Authentication auth,
                                         @PathVariable Long id,
                                         @Valid @RequestBody EnviarAvisoRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(avisoService.enviar((Long) auth.getPrincipal(), id, req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
