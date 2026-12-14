package mz.txapita.ride.controller;

import mz.txapita.ride.dto.DocumentosResponse;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.service.MotoristaService;
import mz.txapita.ride.service.UploadService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/motorista/documentos")
public class UploadController {

    private final UploadService uploadService;
    private final MotoristaService motoristaService;

    public UploadController(UploadService uploadService, MotoristaService motoristaService) {
        this.uploadService = uploadService;
        this.motoristaService = motoristaService;
    }

    /**
     * Upload de um documento específico.
     *
     * tipo: BI | CARTA | LIVRETE | VEICULO | SELFIE_BI
     */
    @PostMapping("/{tipo}")
    public ResponseEntity<?> uploadDocumento(Authentication auth,
                                             @PathVariable String tipo,
                                             @RequestParam("ficheiro") MultipartFile ficheiro) {
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(401).body(Map.of("erro", "Sessão expirada. Faz login novamente."));
        }
        try {
            Long motoristaId = (Long) auth.getPrincipal();
            String url = uploadService.guardar(ficheiro, "documentos",
                    "tx-m" + motoristaId + "-" + tipo.toLowerCase());
            Motorista m = motoristaService.registarDocumento(motoristaId, tipo, url);
            return ResponseEntity.ok(Map.of(
                    "url", url,
                    "tipo", tipo,
                    "documentosCompletos", m.getDocumentosCompletos()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    /**
     * Consulta os documentos do motorista autenticado.
     */
    @GetMapping
    public ResponseEntity<?> obterDocumentos(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(401).body(Map.of("erro", "Sessão expirada. Faz login novamente."));
        }
        Long motoristaId = (Long) auth.getPrincipal();
        Motorista m = motoristaService.obterPorId(motoristaId);
        return ResponseEntity.ok(DocumentosResponse.from(m));
    }
}
