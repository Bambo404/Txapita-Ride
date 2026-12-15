package mz.txapita.ride.repository;

import mz.txapita.ride.entity.AvisoMotorista;
import mz.txapita.ride.entity.EstadoAviso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvisoMotoristaRepository extends JpaRepository<AvisoMotorista, Long> {

    List<AvisoMotorista> findByMotoristaIdOrderByCriadoEmDesc(Long motoristaId);

    Optional<AvisoMotorista> findByIdAndMotoristaId(Long id, Long motoristaId);

    long countByMotoristaIdAndEstado(Long motoristaId, EstadoAviso estado);
}
