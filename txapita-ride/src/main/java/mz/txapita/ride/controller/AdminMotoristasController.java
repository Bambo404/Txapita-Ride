package mz.txapita.ride.controller;

import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.repository.MotoristaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/motoristas")
public class AdminMotoristasController {

    private final MotoristaRepository motoristaRepository;

    public AdminMotoristasController(MotoristaRepository motoristaRepository) {
        this.motoristaRepository = motoristaRepository;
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
                    m.setStatus(StatusMotorista.APROVADO);
                    motoristaRepository.save(m);
                    return ResponseEntity.ok(Map.of("status", "APROVADO"));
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
}
