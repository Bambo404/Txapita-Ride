package mz.txapita.ride.repository;

import mz.txapita.ride.entity.Corrida;
import mz.txapita.ride.entity.StatusCorrida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Repository
public interface CorridaRepository extends JpaRepository<Corrida, Long> {

    List<Corrida> findByPassageiroIdOrderByCriadoEmDesc(Long passageiroId);

    List<Corrida> findByMotoristaIdOrderByCriadoEmDesc(Long motoristaId);

    Optional<Corrida> findByIdAndStatus(Long id, StatusCorrida status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Corrida c
            set c.motoristaId = :motoristaId,
                c.status = :aceita,
                c.aceitoEm = :aceitoEm,
                c.pinValidacao = :pin
            where c.id = :corridaId
              and c.status = :pendente
            """)
    int aceitarPendente(@Param("corridaId") Long corridaId,
                        @Param("motoristaId") Long motoristaId,
                        @Param("aceita") StatusCorrida aceita,
                        @Param("pendente") StatusCorrida pendente,
                        @Param("aceitoEm") LocalDateTime aceitoEm,
                        @Param("pin") String pin);

    List<Corrida> findByStatus(StatusCorrida status);

    Optional<Corrida> findByTokenPartilha(String tokenPartilha);
}
