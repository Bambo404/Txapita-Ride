package mz.txapita.ride.controller;

import mz.txapita.ride.service.UploadService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serve os ficheiros enviados (documentos dos motoristas).
 * ADMIN vê todos; MOTORISTA só vê os seus (prefixo "tx-m{id}-").
 */
@RestController
public class FicheiroController {

    private final UploadService uploadService;

    public FicheiroController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @GetMapping("/uploads/{subpasta}/{nome:.+}")
    public ResponseEntity<Resource> obter(Authentication auth,
                                          @PathVariable String subpasta,
                                          @PathVariable String nome) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean dono = nome.startsWith("tx-m" + auth.getPrincipal() + "-");
        if (!admin && !dono) {
            return ResponseEntity.status(403).build();
        }

        Resource ficheiro = uploadService.carregar(subpasta, nome);
        if (ficheiro == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType tipo = MediaTypeFactory.getMediaType(ficheiro)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.noStore())
                .body(ficheiro);
    }
}
