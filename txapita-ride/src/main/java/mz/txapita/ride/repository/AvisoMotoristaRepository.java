package mz.txapita.ride.repository;

import mz.txapita.ride.entity.AvisoMotorista;
import mz.txapita.ride.entity.EstadoAviso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AvisoMotoristaRepository extends JpaRepository<AvisoMotorista, Long> {

    List<AvisoMotorista> findByMotoristaIdOrderByCriadoEmDesc(Long motoristaId);

    Optional<AvisoMotorista> findByIdAndMotoristaId(Long id, Long motoristaId);

    long countByMotoristaIdAndEstado(Long motoristaId, EstadoAviso estado);

    List<AvisoMotorista> findByLoteIdOrderByIdAsc(String loteId);

    @Query(value = """
            SELECT lote_id AS loteId,
                   MAX(tipo) AS tipo,
                   MAX(titulo) AS titulo,
                   MIN(criado_em) AS criadoEm,
                   COUNT(*) AS total,
                   SUM(CASE WHEN estado = 'ENVIADO' THEN 1 ELSE 0 END) AS naoLidos,
                   SUM(CASE WHEN estado = 'CONFIRMADO' THEN 1 ELSE 0 END) AS confirmados,
                   SUM(CASE WHEN estado = 'RESPONDIDO' THEN 1 ELSE 0 END) AS respondidos
            FROM avisos_motorista
            WHERE lote_id IS NOT NULL
            GROUP BY lote_id
            ORDER BY MIN(criado_em) DESC
            LIMIT 20
            """, nativeQuery = true)
    List<LoteAvisoResumo> resumirLotes();

    interface LoteAvisoResumo {
        String getLoteId();
        String getTipo();
        String getTitulo();
        LocalDateTime getCriadoEm();
        Long getTotal();
        Long getNaoLidos();
        Long getConfirmados();
        Long getRespondidos();
    }
}
