package mz.txapita.ride.repository;

import mz.txapita.ride.entity.LocalReferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocalReferenciaRepository extends JpaRepository<LocalReferencia, Long> {

    /**
     * Pesquisa por nome (case-insensitive, busca parcial).
     * Devolve até 15 resultados.
     */
    @Query("""
        SELECT l FROM LocalReferencia l
        WHERE l.ativo = TRUE
          AND LOWER(l.nome) LIKE LOWER(CONCAT('%', :busca, '%'))
        ORDER BY l.nome ASC
    """)
    List<LocalReferencia> pesquisarPorNome(@Param("busca") String busca);

    List<LocalReferencia> findByCategoriaAndAtivoTrue(String categoria);

    List<LocalReferencia> findByAtivoTrueOrderByNomeAsc();
}
