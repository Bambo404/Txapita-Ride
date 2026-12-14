package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "motoristas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Motorista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 20)
    private String telefone;

    @Column(unique = true, length = 120)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "numero_bi", nullable = false, unique = true, length = 30)
    private String numeroBi;

    @Column(name = "numero_carta", length = 30)
    private String numeroCarta;

    @Column(name = "numero_matricula", nullable = false, unique = true, length = 20)
    private String numeroMatricula;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_veiculo", nullable = false, length = 20)
    private TipoVeiculo tipoVeiculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusMotorista status = StatusMotorista.PENDENTE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean online = false;

    @Column(columnDefinition = "geometry(Point, 4326)")
    private Point localizacao;

    @Column(name = "ultima_atualizacao_gps")
    private LocalDateTime ultimaAtualizacaoGps;

    @Column(name = "codigo_indicacao", unique = true, length = 20)
    private String codigoIndicacao;

    @Column(name = "indicado_por_id")
    private Long indicadoPorId;

    @Column(name = "avaliacao_media", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal avaliacaoMedia = new BigDecimal("5.00");

    @Column(name = "total_viagens", nullable = false)
    @Builder.Default
    private Integer totalViagens = 0;

    // ==================== Documentos (fotos) ====================

    @Column(name = "foto_bi", length = 255)
    private String fotoBi;

    @Column(name = "foto_carta", length = 255)
    private String fotoCarta;

    @Column(name = "foto_livrete", length = 255)
    private String fotoLivrete;

    @Column(name = "foto_veiculo", length = 255)
    private String fotoVeiculo;

    @Column(name = "foto_selfie_bi", length = 255)
    private String fotoSelfieBi;

    @Column(name = "documentos_submetidos_em")
    private LocalDateTime documentosSubmetidosEm;

    @Column(name = "documentos_completos", nullable = false)
    @Builder.Default
    private Boolean documentosCompletos = false;

    // ==================== Suspensão por Cancelamentos ====================

    @Column(name = "cancelamentos_hoje", nullable = false)
    @Builder.Default
    private Integer cancelamentosHoje = 0;

    @Column(name = "data_ultimo_reset_cancelamentos")
    @Builder.Default
    private java.time.LocalDate dataUltimoResetCancelamentos = java.time.LocalDate.now();

    @Column(name = "suspenso_ate")
    private LocalDateTime suspensoAte;

    @Column(name = "motivo_suspensao", length = 255)
    private String motivoSuspensao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    public void prePersist() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    public void preUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }
}
