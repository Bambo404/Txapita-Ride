package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "corridas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Corrida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "passageiro_id", nullable = false)
    private Long passageiroId;

    @Column(name = "motorista_id")
    private Long motoristaId;

    @Column(columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point origem;

    @Column(columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point destino;

    @Column(name = "origem_endereco", length = 255)
    private String origemEndereco;

    @Column(name = "destino_endereco", length = 255)
    private String destinoEndereco;

    @Column(name = "valor_oferecido", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorOferecido;

    @Column(name = "valor_original", precision = 10, scale = 2)
    private BigDecimal valorOriginal;

    @Column(name = "valor_final", precision = 10, scale = 2)
    private BigDecimal valorFinal;

    @Column(name = "modo_urgente", nullable = false)
    @Builder.Default
    private Boolean modoUrgente = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_veiculo", length = 20)
    private TipoVeiculo tipoVeiculo;

    @Column(nullable = false)
    @Builder.Default
    private Boolean bagagem = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private StatusCorrida status = StatusCorrida.PENDENTE;

    @Column(name = "pin_validacao", length = 4)
    private String pinValidacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "aceito_em")
    private LocalDateTime aceitoEm;

    @Column(name = "inicio_em")
    private LocalDateTime inicioEm;

    @Column(name = "fim_em")
    private LocalDateTime fimEm;

    // ==================== Avaliações ====================

    @Column(name = "avaliacao_passageiro")
    private Integer avaliacaoPassageiro;

    @Column(name = "avaliacao_motorista")
    private Integer avaliacaoMotorista;

    @Column(name = "comentario_passageiro", length = 500)
    private String comentarioPassageiro;

    @Column(name = "comentario_motorista", length = 500)
    private String comentarioMotorista;

    @Column(name = "avaliado_em_passageiro")
    private LocalDateTime avaliadoEmPassageiro;

    @Column(name = "avaliado_em_motorista")
    private LocalDateTime avaliadoEmMotorista;

    // ==================== Cancelamento ====================

    @Column(name = "motivo_cancelamento", length = 255)
    private String motivoCancelamento;

    @Column(name = "taxa_cancelamento", precision = 10, scale = 2)
    private BigDecimal taxaCancelamento;

    @Column(name = "taxa_pendente")
    @Builder.Default
    private Boolean taxaPendente = false;

    @Column(name = "cancelado_em")
    private LocalDateTime canceladoEm;

    @Column(name = "cancelado_por", length = 20)
    private String canceladoPor;

    // ==================== Emergência (Botão de Pânico) ====================

    @Column(name = "emergencia_acionada_em")
    private LocalDateTime emergenciaAcionadaEm;

    @Column(name = "emergencia_acionada_por", length = 20)
    private String emergenciaAcionadaPor;   // PASSAGEIRO | MOTORISTA

    @Column(name = "emergencia_lat")
    private Double emergenciaLat;

    @Column(name = "emergencia_lng")
    private Double emergenciaLng;

    @Column(name = "audio_emergencia_url", length = 500)
    private String audioEmergenciaUrl;

    @Column(name = "emergencia_resolvida")
    @Builder.Default
    private Boolean emergenciaResolvida = false;

    @Column(name = "emergencia_resolvida_em")
    private LocalDateTime emergenciaResolvidaEm;

    @Column(name = "emergencia_observacao", length = 500)
    private String emergenciaObservacao;

    @Column(name = "token_partilha", nullable = false, unique = true, updatable = false, length = 36)
    @Builder.Default
    private String tokenPartilha = java.util.UUID.randomUUID().toString();
}
