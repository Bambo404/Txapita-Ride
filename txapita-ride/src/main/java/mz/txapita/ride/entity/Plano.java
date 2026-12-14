package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Plano de assinatura do Txapita Ride.
 * Cada plano define:
 *   - Quanto tempo dura (24h / 7d / 30d / 365d)
 *   - Que raio de pedidos o motorista vê (3km / 5km / 10km / 15km / ilimitado)
 *   - Quanto custa (preço em Meticais)
 */
@Entity
@Table(name = "planos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;   // DIARIO_3KM, SEMANAL_10KM, etc.

    @Column(nullable = false, length = 100)
    private String nome;     // "Diário 3km"

    @Column(length = 255)
    private String descricao;

    @Column(name = "duracao_horas", nullable = false)
    private Integer duracaoHoras;  // 24, 168, 720, 8760

    @Column(name = "raio_km", nullable = false)
    private Integer raioKm;        // 3, 5, 10, 15, 999 (ilimitado)

    @Column(name = "preco_meticais", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoMeticais;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean destaque = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer ordem = 0;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "atualizado_em", nullable = false)
    @Builder.Default
    private LocalDateTime atualizadoEm = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Calcula o preço por dia (para mostrar "equivale a X MT/dia") */
    public BigDecimal getPrecoPorDia() {
        long dias = duracaoHoras / 24;
        if (dias == 0) dias = 1;
        return precoMeticais.divide(BigDecimal.valueOf(dias), 2, java.math.RoundingMode.HALF_UP);
    }
}
