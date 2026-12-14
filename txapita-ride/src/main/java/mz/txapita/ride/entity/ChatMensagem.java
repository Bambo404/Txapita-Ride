package mz.txapita.ride.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_mensagens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "motorista_id", nullable = false)
    private Long motoristaId;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String sala = "GERAL";   // GERAL | TRANSITO | EMERGENCIA

    @Column(columnDefinition = "TEXT")
    private String conteudo;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String tipo = "TEXTO";   // TEXTO | AUDIO | LOCALIZACAO

    @Column(name = "url_audio", length = 255)
    private String urlAudio;

    private Double latitude;

    private Double longitude;

    @Column(name = "enviado_em", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime enviadoEm = LocalDateTime.now();
}
