package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos_assinatura")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoAssinatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "motorista_id", nullable = false)
    private Long motoristaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_plano", nullable = false, length = 30)
    private TipoPlano tipoPlano;

    @Column(name = "valor_meticais", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMeticais;

    @Column(name = "metodo_pagamento", nullable = false, length = 20)
    private String metodoPagamento;   // M_PESA | E_MOLA

    @Column(name = "numero_pagador", nullable = false, length = 20)
    private String numeroPagador;

    @Column(name = "referencia_transacao", length = 100)
    private String referenciaTransacao;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "PENDENTE_PAGAMENTO";

    @Column(name = "assinatura_id")
    private Long assinaturaId;

    @Column(name = "observacao_admin", length = 255)
    private String observacaoAdmin;

    @Column(name = "criado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "confirmado_em")
    private LocalDateTime confirmadoEm;

    @Column(name = "aprovado_em")
    private LocalDateTime aprovadoEm;
}
