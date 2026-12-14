package mz.txapita.ride.repository;

import mz.txapita.ride.entity.Assinatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssinaturaRepository extends JpaRepository<Assinatura, Long> {

    List<Assinatura> findByMotoristaId(Long motoristaId);

    @Query("""
        SELECT a FROM Assinatura a
        WHERE a.motoristaId = :motoristaId
          AND a.ativo = TRUE
          AND a.dataExpiracao > CURRENT_TIMESTAMP
        ORDER BY a.dataExpiracao DESC
    """)
    Optional<Assinatura> findAssinaturaAtivaByMotorista(@Param("motoristaId") Long motoristaId);

    @Query("""
        SELECT a FROM Assinatura a
        WHERE a.ativo = TRUE
          AND a.dataExpiracao < CURRENT_TIMESTAMP
    """)
    List<Assinatura> findAssinaturasExpiradas();
}
