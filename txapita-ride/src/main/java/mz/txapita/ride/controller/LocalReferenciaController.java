package mz.txapita.ride.controller;

import mz.txapita.ride.dto.LocalResponse;
import mz.txapita.ride.repository.LocalReferenciaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locais")
public class LocalReferenciaController {

    private final LocalReferenciaRepository repository;

    public LocalReferenciaController(LocalReferenciaRepository repository) {
        this.repository = repository;
    }

    /**
     * Pesquisa por nome (usado no campo "Para onde vais?").
     * Devolve até 200 locais (para o modal mostrar todos).
     */
    @GetMapping
    public ResponseEntity<List<LocalResponse>> pesquisar(
            @RequestParam(value = "busca", required = false, defaultValue = "") String busca) {
        var lista = busca.isBlank()
                ? repository.findByAtivoTrueOrderByNomeAsc()
                : repository.pesquisarPorNome(busca);
        return ResponseEntity.ok(lista.stream().limit(200).map(LocalResponse::from).toList());
    }

    /**
     * Lista por categoria (usado nos atalhos).
     * Ex: /api/locais/categoria/FACULDADE
     */
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<LocalResponse>> porCategoria(@PathVariable String categoria) {
        var lista = repository.findByCategoriaAndAtivoTrue(categoria.toUpperCase());
        return ResponseEntity.ok(lista.stream().map(LocalResponse::from).toList());
    }
}
