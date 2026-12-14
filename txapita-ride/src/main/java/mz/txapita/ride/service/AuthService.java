package mz.txapita.ride.service;

import mz.txapita.ride.dto.*;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.Passageiro;
import mz.txapita.ride.repository.MotoristaRepository;
import mz.txapita.ride.repository.PassageiroRepository;
import mz.txapita.ride.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final MotoristaService motoristaService;
    private final PassageiroService passageiroService;
    private final MotoristaRepository motoristaRepository;
    private final PassageiroRepository passageiroRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(MotoristaService motoristaService,
                       PassageiroService passageiroService,
                       MotoristaRepository motoristaRepository,
                       PassageiroRepository passageiroRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.motoristaService = motoristaService;
        this.passageiroService = passageiroService;
        this.motoristaRepository = motoristaRepository;
        this.passageiroRepository = passageiroRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse registarMotorista(RegisterMotoristaRequest req) {
        Motorista m = motoristaService.registar(req);
        return gerarResposta(m.getId(), m.getTelefone(), m.getNome(), "MOTORISTA");
    }

    public AuthResponse registarPassageiro(RegisterPassageiroRequest req) {
        Passageiro p = passageiroService.registar(req);
        return gerarResposta(p.getId(), p.getTelefone(), p.getNome(), "PASSAGEIRO");
    }

    public AuthResponse login(LoginRequest req) {
        if ("MOTORISTA".equalsIgnoreCase(req.tipo())) {
            Motorista m = motoristaRepository.findByTelefone(req.telefone())
                    .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));
            if (!passwordEncoder.matches(req.senha(), m.getSenhaHash())) {
                throw new IllegalArgumentException("Credenciais inválidas.");
            }
            return gerarResposta(m.getId(), m.getTelefone(), m.getNome(), "MOTORISTA");
        } else if ("PASSAGEIRO".equalsIgnoreCase(req.tipo())) {
            Passageiro p = passageiroRepository.findByTelefone(req.telefone())
                    .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));
            if (!passwordEncoder.matches(req.senha(), p.getSenhaHash())) {
                throw new IllegalArgumentException("Credenciais inválidas.");
            }
            return gerarResposta(p.getId(), p.getTelefone(), p.getNome(), "PASSAGEIRO");
        }
        throw new IllegalArgumentException("Tipo inválido. Use MOTORISTA ou PASSAGEIRO.");
    }

    private AuthResponse gerarResposta(Long id, String telefone, String nome, String tipo) {
        String access = jwtService.gerarAccessToken(id, telefone, tipo);
        String refresh = jwtService.gerarRefreshToken(id, telefone, tipo);
        return new AuthResponse(access, refresh, tipo, id, nome);
    }
}
