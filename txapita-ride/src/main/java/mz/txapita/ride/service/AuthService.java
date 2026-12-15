package mz.txapita.ride.service;

import io.jsonwebtoken.Claims;
import mz.txapita.ride.security.EstadoContaService;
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
    private final EstadoContaService estadoContaService;

    public AuthService(MotoristaService motoristaService,
                       PassageiroService passageiroService,
                       MotoristaRepository motoristaRepository,
                       PassageiroRepository passageiroRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       EstadoContaService estadoContaService) {
        this.motoristaService = motoristaService;
        this.passageiroService = passageiroService;
        this.motoristaRepository = motoristaRepository;
        this.passageiroRepository = passageiroRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.estadoContaService = estadoContaService;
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
            if (!estadoContaService.contaAtiva("MOTORISTA", m.getId())) {
                throw new IllegalArgumentException("Conta bloqueada.");
            }
            return gerarResposta(m.getId(), m.getTelefone(), m.getNome(), "MOTORISTA");
        } else if ("PASSAGEIRO".equalsIgnoreCase(req.tipo())) {
            Passageiro p = passageiroRepository.findByTelefone(req.telefone())
                    .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));
            if (!passwordEncoder.matches(req.senha(), p.getSenhaHash())) {
                throw new IllegalArgumentException("Credenciais inválidas.");
            }
            if (!estadoContaService.contaAtiva("PASSAGEIRO", p.getId())) {
                throw new IllegalArgumentException("Conta bloqueada.");
            }
            return gerarResposta(p.getId(), p.getTelefone(), p.getNome(), "PASSAGEIRO");
        }
        throw new IllegalArgumentException("Tipo inválido. Use MOTORISTA ou PASSAGEIRO.");
    }

    public AuthResponse renovar(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.validarRefreshToken(refreshToken);
        } catch (Exception e) {
            throw new IllegalArgumentException("Refresh token inválido.");
        }
        Long id = claims.get("uid", Long.class);
        String tipo = claims.get("tipo", String.class);
        if (!estadoContaService.contaAtiva(tipo, id)) {
            throw new IllegalArgumentException("Conta bloqueada.");
        }
        if ("MOTORISTA".equals(tipo)) {
            Motorista m = motoristaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido."));
            return gerarResposta(m.getId(), m.getTelefone(), m.getNome(), tipo);
        }
        if ("PASSAGEIRO".equals(tipo)) {
            Passageiro p = passageiroRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido."));
            return gerarResposta(p.getId(), p.getTelefone(), p.getNome(), tipo);
        }
        throw new IllegalArgumentException("Refresh token inválido.");
    }

    private AuthResponse gerarResposta(Long id, String telefone, String nome, String tipo) {
        String access = jwtService.gerarAccessToken(id, telefone, tipo);
        String refresh = jwtService.gerarRefreshToken(id, telefone, tipo);
        return new AuthResponse(access, refresh, tipo, id, nome);
    }
}
