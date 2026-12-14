package mz.txapita.ride.service;

import mz.txapita.ride.dto.AdminAuthResponse;
import mz.txapita.ride.dto.AdminLoginRequest;
import mz.txapita.ride.entity.Admin;
import mz.txapita.ride.repository.AdminRepository;
import mz.txapita.ride.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AdminAuthService(AdminRepository adminRepository,
                            PasswordEncoder passwordEncoder,
                            JwtService jwtService) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AdminAuthResponse login(AdminLoginRequest req) {
        Admin admin = adminRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas."));

        if (!admin.getAtivo()) {
            throw new IllegalStateException("Conta desativada.");
        }

        if (!passwordEncoder.matches(req.senha(), admin.getSenhaHash())) {
            throw new IllegalArgumentException("Credenciais inválidas.");
        }

        admin.setUltimoAcesso(LocalDateTime.now());
        adminRepository.save(admin);

        String token = jwtService.gerarAccessToken(admin.getId(), admin.getEmail(), "ADMIN");
        return new AdminAuthResponse(token, admin.getEmail(), admin.getNome(), admin.getId());
    }
}
