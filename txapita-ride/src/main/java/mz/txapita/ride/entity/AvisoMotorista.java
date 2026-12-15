package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Mensagem do admin para um motorista (ex.: convocação para inspeção da viatura).
 */
@Entity
@Table(name = "avisos_motorista")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvisoMotorista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "motorista_id", nullable = false)
    private Long motoristaId;

    @Column(name = "admin_id")
    private Long adminId;

    @Column(name = "lote_id", length = 36)
    private String loteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TipoAviso tipo = TipoAviso.INFORMACAO;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "data_agendada")
    private LocalDateTime dataAgendada;

    @Column(length = 255)
    private String local;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoAviso estado = EstadoAviso.ENVIADO;

    @Column(columnDefinition = "TEXT")
    private String resposta;

    @Column(name = "lido_em")
    private LocalDateTime lidoEm;

    @Column(name = "respondido_em")
    private LocalDateTime respondidoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();
}
