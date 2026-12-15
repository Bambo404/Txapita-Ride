package mz.txapita.ride.security;

import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.repository.AdminRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.repository.PassageiroRepository;
import org.springframework.stereotype.Service;

/**
 * Verifica se a conta associada a um token continua ativa
 * (ex.: motorista banido ou admin desativado depois do login).
 */
@Service
public class EstadoContaService {

    private final MotoristaRepository motoristaRepository;
    private final PassageiroRepository passageiroRepository;
    private final AdminRepository adminRepository;

    public EstadoContaService(MotoristaRepository motoristaRepository,
                              PassageiroRepository passageiroRepository,
                              AdminRepository adminRepository) {
        this.motoristaRepository = motoristaRepository;
        this.passageiroRepository = passageiroRepository;
        this.adminRepository = adminRepository;
    }

    public boolean contaAtiva(String tipo, Long id) {
        if (tipo == null || id == null) return false;
        return switch (tipo) {
            case "MOTORISTA" -> motoristaRepository.findById(id)
                    .map(m -> m.getStatus() != StatusMotorista.BANIDO)
                    .orElse(false);
            case "PASSAGEIRO" -> passageiroRepository.findById(id)
                    .map(p -> p.getStatus() == null || "ATIVO".equals(p.getStatus()))
                    .orElse(false);
            case "ADMIN" -> adminRepository.findById(id)
                    .map(a -> Boolean.TRUE.equals(a.getAtivo()))
                    .orElse(false);
            default -> false;
        };
    }
}
