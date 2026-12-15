package mz.txapita.ride.config;

import mz.txapita.ride.entity.Admin;
import mz.txapita.ride.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria ou atualiza o admin definido por APP_ADMIN_EMAIL / APP_ADMIN_SENHA no arranque.
 * Sem estas variáveis não faz nada.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final int SENHA_MINIMA = 12;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.senha:}")
    private String senha;

    @Value("${app.admin.nome:Admin Txapita}")
    private String nome;

    public AdminBootstrap(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return;
        }
        if (senha.length() < SENHA_MINIMA) {
            throw new IllegalStateException(
                    "APP_ADMIN_SENHA deve ter pelo menos " + SENHA_MINIMA + " caracteres.");
        }

        Admin admin = adminRepository.findByEmail(email).orElseGet(() -> {
            Admin novo = new Admin();
            novo.setEmail(email);
            novo.setNome(nome);
            return novo;
        });
        admin.setSenhaHash(passwordEncoder.encode(senha));
        admin.setAtivo(true);
        adminRepository.save(admin);
        log.info("[ADMIN] Admin {} configurado a partir das variáveis de ambiente.", email);
    }
}
