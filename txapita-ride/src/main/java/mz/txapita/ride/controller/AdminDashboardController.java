package mz.txapita.ride.controller;

import mz.txapita.ride.dto.DashboardMetrics;
import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusCorrida;
import mz.txapita.ride.entity.StatusMotorista;
import mz.txapita.ride.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final MotoristaRepository motoristaRepository;
    private final PassageiroRepository passageiroRepository;
    private final CorridaRepository corridaRepository;
    private final PagamentoAssinaturaRepository pagamentoRepository;

    public AdminDashboardController(MotoristaRepository motoristaRepository,
                                     PassageiroRepository passageiroRepository,
                                     CorridaRepository corridaRepository,
                                     PagamentoAssinaturaRepository pagamentoRepository) {
        this.motoristaRepository = motoristaRepository;
        this.passageiroRepository = passageiroRepository;
        this.corridaRepository = corridaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @GetMapping("/metricas")
    public ResponseEntity<?> metricas() {
        List<Motorista> todosMotoristas = motoristaRepository.findAll();
        long online = todosMotoristas.stream().filter(m -> Boolean.TRUE.equals(m.getOnline())).count();
        long aprovados = todosMotoristas.stream().filter(m -> m.getStatus() == StatusMotorista.APROVADO).count();
        long pendentes = todosMotoristas.stream().filter(m -> m.getStatus() == StatusMotorista.PENDENTE).count();
        long suspensos = todosMotoristas.stream().filter(m -> m.getStatus() == StatusMotorista.SUSPENSO).count();

        List<Corrida> todas = corridaRepository.findAll();
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atTime(LocalTime.MIN);

        long corridasHoje = todas.stream()
                .filter(c -> c.getCriadoEm() != null && c.getCriadoEm().isAfter(inicioDia))
                .count();
        long corridasMes = todas.stream()
                .filter(c -> c.getCriadoEm() != null && c.getCriadoEm().isAfter(inicioMes))
                .count();
        long emAndamento = todas.stream()
                .filter(c -> c.getStatus() == StatusCorrida.EM_ANDAMENTO || c.getStatus() == StatusCorrida.ACEITA)
                .count();

        BigDecimal receitaMes = BigDecimal.ZERO;
        BigDecimal receitaTotal = BigDecimal.ZERO;
        // TODO: Calcular receita real quando ligarmos pagamentos aprovados

        long pagamentosPendentes = pagamentoRepository
                .findByStatusOrderByCriadoEmDesc("PENDENTE_APROVACAO").size();

        DashboardMetrics metrics = new DashboardMetrics(
                todosMotoristas.size(),
                online,
                aprovados,
                pendentes,
                suspensos,
                passageiroRepository.count(),
                corridasHoje,
                corridasMes,
                todas.size(),
                emAndamento,
                receitaMes,
                receitaTotal,
                pagamentosPendentes
        );

        return ResponseEntity.ok(metrics);
    }
}
