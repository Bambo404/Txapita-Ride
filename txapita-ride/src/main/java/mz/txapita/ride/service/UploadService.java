package mz.txapita.ride.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

/**
 * Serviço responsável por gravar ficheiros enviados (documentos, fotos).
 * Os ficheiros são guardados em disco e servidos em /uploads/** só a utilizadores autorizados.
 */
@Service
public class UploadService {

    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of(
            "jpg", "jpeg", "png", "webp"
    );
    private static final long TAMANHO_MAX = 10 * 1024 * 1024; // 10 MB

    @Value("${app.uploads.pasta}")
    private String pastaUploads;

    /**
     * Guarda um ficheiro e devolve o URL público (ex: /uploads/documentos/tx-123_bi.jpg).
     */
    public String guardar(MultipartFile ficheiro, String subpasta, String prefixo) {
        if (ficheiro == null || ficheiro.isEmpty()) {
            throw new IllegalArgumentException("Ficheiro vazio.");
        }
        if (ficheiro.getSize() > TAMANHO_MAX) {
            throw new IllegalArgumentException("Ficheiro demasiado grande (máx 10 MB).");
        }

        String nomeOriginal = ficheiro.getOriginalFilename();
        if (nomeOriginal == null) {
            throw new IllegalArgumentException("Nome do ficheiro inválido.");
        }
        String extensao = nomeOriginal.contains(".")
                ? nomeOriginal.substring(nomeOriginal.lastIndexOf('.') + 1).toLowerCase()
                : "jpg";

        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new IllegalArgumentException("Extensão não permitida: " + extensao);
        }

        try {
            Path dir = Paths.get(pastaUploads, subpasta);
            Files.createDirectories(dir);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nomeFinal = prefixo + "_" + timestamp + "_" + UUID.randomUUID().toString().substring(0, 6)
                    + "." + extensao;

            Path destino = dir.resolve(nomeFinal);
            ficheiro.transferTo(destino.toFile());

            return "/uploads/" + subpasta + "/" + nomeFinal;
        } catch (IOException e) {
            throw new RuntimeException("Erro a guardar ficheiro: " + e.getMessage(), e);
        }
    }

    /**
     * Devolve um ficheiro guardado, ou null se não existir.
     * Rejeita nomes que tentem sair da pasta de uploads.
     */
    public Resource carregar(String subpasta, String nome) {
        Path base = Paths.get(pastaUploads).toAbsolutePath().normalize();
        Path ficheiro = base.resolve(subpasta).resolve(nome).normalize();
        if (!ficheiro.startsWith(base.resolve(subpasta).normalize()) || !Files.isRegularFile(ficheiro)) {
            return null;
        }
        return new PathResource(ficheiro);
    }
}
