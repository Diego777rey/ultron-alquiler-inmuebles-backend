package com.dev.ultron.repository.inmuebles;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Inquilino;

@Repository
public interface InquilinoRepository extends JpaRepository<Inquilino, Long> {

    @Query("""
            SELECT i FROM Inquilino i
            WHERE i.alquiler.id_alquiler = :idAlquiler
              AND i.cliente.id_cliente = :idCliente
            """)
    Optional<Inquilino> findByAlquilerAndCliente(@Param("idAlquiler") Long idAlquiler, @Param("idCliente") Long idCliente);

    @Query("SELECT COUNT(i) FROM Inquilino i WHERE i.alquiler.id_alquiler = :idAlquiler")
    long countByAlquilerId(@Param("idAlquiler") Long idAlquiler);

    @Query("""
            SELECT i FROM Inquilino i
            JOIN FETCH i.alquiler a
            JOIN FETCH a.inmueble
            JOIN FETCH i.cliente c
            JOIN FETCH c.persona
            WHERE a.id_alquiler = :idAlquiler
            ORDER BY i.id_inquilino
            """)
    List<Inquilino> findByAlquiler(@Param("idAlquiler") Long idAlquiler);

    @Query("""
            SELECT i FROM Inquilino i
            JOIN FETCH i.alquiler a
            JOIN FETCH a.inmueble
            JOIN FETCH i.cliente c
            JOIN FETCH c.persona
            ORDER BY i.id_inquilino DESC
            """)
    List<Inquilino> findAllDetalle();
}
