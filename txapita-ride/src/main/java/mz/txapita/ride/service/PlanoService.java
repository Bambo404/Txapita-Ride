package mz.txapita.ride.service;

import mz.txapita.ride.dto.PlanoResponse;
import mz.txapita.ride.entity.Plano;
import mz.txapita.ride.repository.PlanoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PlanoService {

    private final PlanoRepository planoRepository;

    public PlanoService(PlanoRepository planoRepository) {
        this.planoRepository = planoRepository;
    }

    /**
     * Lista todos os planos ativos com poupança calculada.
     */
    public List<PlanoResponse> listarAtivos() {
        List<Plano> planos = planoRepository.findByAtivoTrueOrderByOrdemAsc();

        return planos.stream().map(p -> {
            // Encontra o diário equivalente (mesmo raio)
            Optional<Plano> diarioEquiv = planos.stream()
                    .filter(d -> d.getDuracaoHoras() == 24
                            && d.getRaioKm().equals(p.getRaioKm()))
                    .findFirst();

            return PlanoResponse.from(p, diarioEquiv.orElse(null));
        }).toList();
    }

    public Plano obterPorId(Long id) {
        return planoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plano não encontrado."));
    }

    public Plano obterPorCodigo(String codigo) {
        return planoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Plano não encontrado."));
    }

    /**
     * Admin: atualiza preço de um plano.
     */
    @Transactional
    public PlanoResponse atualizarPreco(Long planoId, BigDecimal novoPreco) {
        Plano p = obterPorId(planoId);
        p.setPrecoMeticais(novoPreco);
        return PlanoResponse.from(planoRepository.save(p));
    }

    /**
     * Admin: ativa/desativa um plano.
     */
    @Transactional
    public PlanoResponse toggleAtivo(Long planoId) {
        Plano p = obterPorId(planoId);
        p.setAtivo(!p.getAtivo());
        return PlanoResponse.from(planoRepository.save(p));
    }
}
