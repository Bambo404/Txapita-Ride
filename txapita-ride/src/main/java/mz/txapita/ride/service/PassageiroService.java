package mz.txapita.ride.service;

import mz.txapita.ride.dto.RegisterPassageiroRequest;
import mz.txapita.ride.entity.Passageiro;
import mz.txapita.ride.repository.PassageiroRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PassageiroService {

    private final PassageiroRepository passageiroRepository;
    private final PasswordEncoder passwordEncoder;

    public PassageiroService(PassageiroRepository passageiroRepository, PasswordEncoder passwordEncoder) {
        this.passageiroRepository = passageiroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Passageiro registar(RegisterPassageiroRequest req) {
        if (passageiroRepository.findByTelefone(req.telefone()).isPresent()) {
            throw new IllegalArgumentException("Telefone já registado.");
        }
        Passageiro p = Passageiro.builder()
                .nome(req.nome())
                .telefone(req.telefone())
                .senhaHash(passwordEncoder.encode(req.senha()))
                .build();
        return passageiroRepository.save(p);
    }

    /**
     * Recalcula a média de avaliação do passageiro com base numa nova nota.
     */
    @Transactional
    public void atualizarMedia(Long passageiroId, int novaNota) {
        Passageiro p = passageiroRepository.findById(passageiroId)
                .orElseThrow(() -> new IllegalArgumentException("Passageiro não encontrado."));

        int totalAnterior = p.getTotalViagens() != null ? p.getTotalViagens() : 0;
        java.math.BigDecimal mediaAnterior = p.getAvaliacaoMedia() != null
                ? p.getAvaliacaoMedia()
                : new java.math.BigDecimal("5.00");

        java.math.BigDecimal somaAnterior = mediaAnterior.multiply(java.math.BigDecimal.valueOf(totalAnterior));
        java.math.BigDecimal novaMedia = somaAnterior.add(java.math.BigDecimal.valueOf(novaNota))
                .divide(java.math.BigDecimal.valueOf(totalAnterior + 1), 2, java.math.RoundingMode.HALF_UP);

        p.setAvaliacaoMedia(novaMedia);
        p.setTotalViagens(totalAnterior + 1);
        passageiroRepository.save(p);
    }
}
