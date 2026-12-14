package mz.txapita.ride.repository;

import mz.txapita.ride.entity.Passageiro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PassageiroRepository extends JpaRepository<Passageiro, Long> {
    Optional<Passageiro> findByTelefone(String telefone);
}
