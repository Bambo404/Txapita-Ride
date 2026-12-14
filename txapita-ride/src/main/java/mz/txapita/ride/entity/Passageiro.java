package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "passageiros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Passageiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 20)
    private String telefone;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "telefone_verificado", nullable = false)
    @Builder.Default
    private Boolean telefoneVerificado = false;

    @Column(name = "numero_bi", length = 30)
    private String numeroBi;

    @Column(name = "foto_perfil_url")
    private String fotoPerfilUrl;

    @Column(name = "carteira_movel", length = 20)
    private String carteiraMovel;

    @Column(name = "numero_carteira", length = 20)
    private String numeroCarteira;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVO";

    @Column(name = "avaliacao_media", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal avaliacaoMedia = new BigDecimal("5.00");

    @Column(name = "total_viagens", nullable = false)
    @Builder.Default
    private Integer totalViagens = 0;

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
