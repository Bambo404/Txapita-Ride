package mz.txapita.ride.repository;

import mz.txapita.ride.entity.PagamentoAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PagamentoAssinaturaRepository extends JpaRepository<PagamentoAssinatura, Long> {

    List<PagamentoAssinatura> findByMotoristaIdOrderByCriadoEmDesc(Long motoristaId);

    List<PagamentoAssinatura> findByStatusOrderByCriadoEmDesc(String status);

    Optional<PagamentoAssinatura> findByIdAndStatus(Long id, String status);
}
