package com.dev.ultron.repository.inmuebles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Deuda;

@Repository
public interface DeudaRepository extends JpaRepository<Deuda, Long> {

    @Query("SELECT d FROM Deuda d WHERE d.alquiler.id_alquiler = :idAlquiler AND d.periodo = :periodo")
    Optional<Deuda> findByAlquilerAndPeriodo(@Param("idAlquiler") Long idAlquiler, @Param("periodo") LocalDate periodo);

    @Query("SELECT COUNT(d) FROM Deuda d WHERE d.alquiler.id_alquiler = :idAlquiler AND d.estado = :estado")
    long countByAlquilerAndEstado(@Param("idAlquiler") Long idAlquiler, @Param("estado") String estado);

    @Query("""
            SELECT d FROM Deuda d
            JOIN FETCH d.alquiler a
            JOIN FETCH a.inmueble
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE c.id_cliente = :idCliente
              AND d.estado = 'PENDIENTE'
            ORDER BY d.periodo, d.id_deuda
            """)
    List<Deuda> findPendientesPorCliente(@Param("idCliente") Long idCliente);

    @Query("""
            SELECT d FROM Deuda d
            JOIN FETCH d.alquiler a
            JOIN FETCH a.inmueble
            JOIN FETCH a.cliente c
            JOIN FETCH c.persona
            WHERE d.id_deuda IN :ids
            """)
    List<Deuda> findDetalleByIds(@Param("ids") List<Long> ids);
}
