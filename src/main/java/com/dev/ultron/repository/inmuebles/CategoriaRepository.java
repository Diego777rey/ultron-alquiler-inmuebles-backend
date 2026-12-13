package com.dev.ultron.repository.inmuebles;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByTipoAndNombre(String tipo, String nombre);

    List<Categoria> findByTipoAndEstadoTrueOrderByNombreAsc(String tipo);

    List<Categoria> findByEstadoTrueOrderByTipoAscNombreAsc();

    Page<Categoria> findAllByOrderByTipoAscNombreAsc(Pageable pageable);

    Page<Categoria> findByTipoOrderByNombreAsc(String tipo, Pageable pageable);

    @Query(
            value = """
                    SELECT c FROM Categoria c
                    WHERE (:tipo IS NULL OR c.tipo = :tipo)
                      AND (:filter IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filter, '%')))
                    ORDER BY c.tipo, c.nombre
                    """,
            countQuery = """
                    SELECT COUNT(c) FROM Categoria c
                    WHERE (:tipo IS NULL OR c.tipo = :tipo)
                      AND (:filter IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filter, '%')))
                    """)
    Page<Categoria> search(@Param("tipo") String tipo, @Param("filter") String filter, Pageable pageable);
}
