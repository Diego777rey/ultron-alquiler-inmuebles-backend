package com.dev.ultron.repository.inmuebles;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Inmueble;

@Repository
public interface InmuebleRepository extends JpaRepository<Inmueble, Long> {

    @Query("""
            SELECT i FROM Inmueble i
            LEFT JOIN FETCH i.categoriaCasa
            LEFT JOIN FETCH i.categoriaMecanizada
            LEFT JOIN FETCH i.categoriaPastura
            LEFT JOIN FETCH i.categoriaBosque
            WHERE i.id_inmueble = :id
            """)
    java.util.Optional<Inmueble> findDetalle(@Param("id") Long id);

    @Query(
            value = """
                    SELECT i FROM Inmueble i
                    LEFT JOIN FETCH i.categoriaCasa
                    LEFT JOIN FETCH i.categoriaMecanizada
                    LEFT JOIN FETCH i.categoriaPastura
                    LEFT JOIN FETCH i.categoriaBosque
                    WHERE LOWER(i.nombre) LIKE LOWER(CONCAT('%', :filter, '%'))
                       OR LOWER(COALESCE(i.ubicacion, '')) LIKE LOWER(CONCAT('%', :filter, '%'))
                       OR LOWER(i.tipo) LIKE LOWER(CONCAT('%', :filter, '%'))
                    ORDER BY i.id_inmueble DESC
                    """,
            countQuery = """
                    SELECT COUNT(i) FROM Inmueble i
                    WHERE LOWER(i.nombre) LIKE LOWER(CONCAT('%', :filter, '%'))
                       OR LOWER(COALESCE(i.ubicacion, '')) LIKE LOWER(CONCAT('%', :filter, '%'))
                       OR LOWER(i.tipo) LIKE LOWER(CONCAT('%', :filter, '%'))
                    """)
    Page<Inmueble> search(@Param("filter") String filter, Pageable pageable);

    @Query(
            value = """
                    SELECT i FROM Inmueble i
                    LEFT JOIN FETCH i.categoriaCasa
                    LEFT JOIN FETCH i.categoriaMecanizada
                    LEFT JOIN FETCH i.categoriaPastura
                    LEFT JOIN FETCH i.categoriaBosque
                    ORDER BY i.id_inmueble DESC
                    """,
            countQuery = "SELECT COUNT(i) FROM Inmueble i")
    Page<Inmueble> findRecientes(Pageable pageable);
}
