package mz.txapita.ride.repository;

import mz.txapita.ride.entity.Motorista;
import mz.txapita.ride.entity.StatusMotorista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MotoristaRepository extends JpaRepository<Motorista, Long> {

    Optional<Motorista> findByTelefone(String telefone);
    Optional<Motorista> findByNumeroBi(String numeroBi);
    Optional<Motorista> findByNumeroMatricula(String numeroMatricula);
    List<Motorista> findByStatus(StatusMotorista status);

    /**
     * Versão COM filtro de tipo de veículo.
     * Força CAST para evitar problemas de tipo no Postgres.
     */
    @Query(value = """
        SELECT m.* FROM motoristas m
        JOIN assinaturas a ON a.motorista_id = m.id
        WHERE m.online = TRUE
          AND m.status = 'APROVADO'
          AND (m.suspenso_ate IS NULL OR m.suspenso_ate < NOW())
          AND a.ativo = TRUE
          AND a.data_expiracao > NOW()
          AND m.tipo_veiculo = CAST(:tipoVeiculo AS varchar)
          AND ST_DWithin(
                m.localizacao::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                a.raio_km * 1000
              )
        ORDER BY ST_Distance(
                m.localizacao::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
              )
        LIMIT :limite
        """, nativeQuery = true)
    List<Motorista> findMotoristasProximosComTipo(
            @Param("longitude") double longitude,
            @Param("latitude") double latitude,
            @Param("tipoVeiculo") String tipoVeiculo,
            @Param("limite") int limite
    );

    /**
     * Versão SEM filtro de tipo (fallback).
     */
    @Query(value = """
        SELECT m.* FROM motoristas m
        JOIN assinaturas a ON a.motorista_id = m.id
        WHERE m.online = TRUE
          AND m.status = 'APROVADO'
          AND (m.suspenso_ate IS NULL OR m.suspenso_ate < NOW())
          AND a.ativo = TRUE
          AND a.data_expiracao > NOW()
          AND ST_DWithin(
                m.localizacao::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                a.raio_km * 1000
              )
        ORDER BY ST_Distance(
                m.localizacao::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
              )
        LIMIT :limite
        """, nativeQuery = true)
    List<Motorista> findMotoristasProximosSemTipo(
            @Param("longitude") double longitude,
            @Param("latitude") double latitude,
            @Param("limite") int limite
    );
}
