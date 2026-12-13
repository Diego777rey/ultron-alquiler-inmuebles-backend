package com.dev.ultron.repository.inmuebles;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Alquiler;

@Repository
public interface AlquilerRepository extends JpaRepository<Alquiler, Long> {

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Alquiler a WHERE a.inmueble.id_inmueble = :idInmueble")
    boolean existsByInmuebleId(@Param("idInmueble") Long idInmueble);

    @Query("""
            SELECT a FROM Alquiler a
            WHERE a.inmueble.id_inmueble = :idInmueble
              AND a.parte = :parte
              AND a.estado = :estado
            """)
    Optional<Alquiler> findActivoPorParte(@Param("idInmueble") Long idInmueble,
                                          @Param("parte") String parte,
                                          @Param("estado") String estado);

    @Query("""
            SELECT a FROM Alquiler a
            JOIN FETCH a.inmueble i
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE a.id_alquiler = :id
            """)
    Optional<Alquiler> findDetalle(@Param("id") Long id);

    @Query("""
            SELECT a FROM Alquiler a
            JOIN FETCH a.inmueble i
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE i.id_inmueble = :idInmueble
            ORDER BY a.fechaInicio DESC, a.id_alquiler DESC
            """)
    List<Alquiler> findByInmueble(@Param("idInmueble") Long idInmueble);

    @Query("""
            SELECT a FROM Alquiler a
            JOIN FETCH a.inmueble i
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE a.estado = 'ACTIVO'
            ORDER BY a.id_alquiler DESC
            """)
    List<Alquiler> findActivos();

    @Query("""
            SELECT a FROM Alquiler a
            JOIN FETCH a.inmueble i
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE c.id_cliente = :idCliente
            ORDER BY a.fechaInicio DESC, a.id_alquiler DESC
            """)
    List<Alquiler> findByCliente(@Param("idCliente") Long idCliente);
}
