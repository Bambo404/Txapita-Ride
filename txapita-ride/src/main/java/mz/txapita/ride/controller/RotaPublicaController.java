package mz.txapita.ride.controller;

import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.repository.CorridaRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Endpoint público para partilha de rota.
 * Sem autenticação — usado para que família/amigos possam acompanhar.
 * O link usa um token aleatório da corrida, não o ID sequencial.
 */
@RestController
@RequestMapping("/api/public/rota")
public class RotaPublicaController {

    private final CorridaRepository corridaRepository;
    private final MotoristaRepository motoristaRepository;

    public RotaPublicaController(CorridaRepository corridaRepository,
                                  MotoristaRepository motoristaRepository) {
        this.corridaRepository = corridaRepository;
        this.motoristaRepository = motoristaRepository;
    }

    @GetMapping("/{tokenPartilha}")
    public ResponseEntity<?> obterRota(@PathVariable String tokenPartilha) {
        Corrida corrida = corridaRepository.findByTokenPartilha(tokenPartilha).orElse(null);
        if (corrida == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("corridaId", corrida.getId());
        resp.put("status", corrida.getStatus().name());
        resp.put("origemLat", corrida.getOrigem().getY());
        resp.put("origemLng", corrida.getOrigem().getX());
        resp.put("destinoLat", corrida.getDestino().getY());
        resp.put("destinoLng", corrida.getDestino().getX());
        resp.put("origemEndereco", corrida.getOrigemEndereco());
        resp.put("destinoEndereco", corrida.getDestinoEndereco());
        resp.put("criadoEm", corrida.getCriadoEm());
        resp.put("valor", corrida.getValorFinal() != null
                ? corrida.getValorFinal()
                : corrida.getValorOferecido());

        if (corrida.getMotoristaId() != null) {
            Motorista m = motoristaRepository.findById(corrida.getMotoristaId()).orElse(null);
            if (m != null) {
                resp.put("motoristaNome", m.getNome());
                resp.put("motoristaAvaliacao", m.getAvaliacaoMedia());
                resp.put("motoristaTipoVeiculo", m.getTipoVeiculo().name());
                resp.put("motoristaMatricula", m.getNumeroMatricula());
            }
        }

        return ResponseEntity.ok(resp);
    }
}
