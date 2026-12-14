package mz.txapita.ride.service;

import mz.txapita.ride.entity.Assinatura;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.repository.AssinaturaRepository;
import mz.txapita.ride.repository.MotoristaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Job agendado que verifica assinaturas expiradas e bloqueia motoristas.
 *
 * Roda todos os dias à meia-noite (hora de Maputo).
 * Também roda no arranque da aplicação (initialDelay=60s).
 */
@Component
public class AssinaturaScheduler {

    private static final Logger log = LoggerFactory.getLogger(AssinaturaScheduler.class);

    private final AssinaturaRepository assinaturaRepository;
    private final MotoristaRepository motoristaRepository;
    private final MotoristaService motoristaService;

    public AssinaturaScheduler(AssinaturaRepository assinaturaRepository,
                               MotoristaRepository motoristaRepository,
                               MotoristaService motoristaService) {
        this.assinaturaRepository = assinaturaRepository;
        this.motoristaRepository = motoristaRepository;
        this.motoristaService = motoristaService;
    }

    /**
     * Roda todos os dias às 00:00 (hora de Maputo).
     * cron = seg min hora dia mês dia-semana
     */
    @Scheduled(cron = "0 0 0 * * *", zone = "Africa/Maputo")
    @Transactional
    public void expirarAssinaturas() {
        log.info("[SCHEDULER] A verificar assinaturas expiradas...");

        List<Assinatura> expiradas = assinaturaRepository.findAssinaturasExpiradas();
        if (expiradas.isEmpty()) {
            log.info("[SCHEDULER] Nenhuma assinatura expirada.");
            return;
        }

        for (Assinatura a : expiradas) {
            a.setAtivo(false);

            // Verificar se o motorista tem outra assinatura ativa (renovação)
            boolean temOutraAtiva = assinaturaRepository
                    .findAssinaturaAtivaByMotorista(a.getMotoristaId())
                    .filter(outra -> !outra.getId().equals(a.getId()))
                    .isPresent();

            if (!temOutraAtiva) {
                motoristaRepository.findById(a.getMotoristaId()).ifPresent(m -> {
                    m.setOnline(false);
                    motoristaRepository.save(m);
                    log.info("[SCHEDULER] Motorista {} colocado OFFLINE (assinatura expirada).", m.getId());
                });
            }
        }
        assinaturaRepository.saveAll(expiradas);
        log.info("[SCHEDULER] {} assinaturas expiradas processadas.", expiradas.size());
    }

    /**
     * Reset diário do contador de cancelamentos dos motoristas (RN.6).
     * Roda todos os dias à meia-noite (hora de Maputo).
     */
    @Scheduled(cron = "0 0 0 * * *", zone = "Africa/Maputo")
    @Transactional
    public void resetarCancelamentos() {
        log.info("[SCHEDULER] A resetar contadores de cancelamento diários...");
        motoristaService.resetarContadoresCancelamento();
        log.info("[SCHEDULER] Contadores resetados.");
    }

    /**
     * Roda 30 segundos após o arranque da aplicação (útil para testes).
     */
    @Scheduled(initialDelay = 30000, fixedDelay = Long.MAX_VALUE)
    public void executarNoArranque() {
        log.info("[SCHEDULER] Verificação inicial de assinaturas no arranque.");
        expirarAssinaturas();
    }
}
