package com.dev.ultron.repository.caja;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.caja.MovimientoCaja;

@Repository
public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    @Query("SELECT COUNT(m) FROM MovimientoCaja m WHERE m.caja.id_caja = :idCaja")
    long countByCajaId(@Param("idCaja") Long idCaja);

    @Query(
            value = """
                    SELECT m FROM MovimientoCaja m
                    JOIN FETCH m.caja
                    LEFT JOIN FETCH m.cajaContraparte
                    LEFT JOIN FETCH m.cobro
                    WHERE m.caja.id_caja = :idCaja
                    ORDER BY m.fecha DESC, m.id_movimiento DESC
                    """,
            countQuery = """
                    SELECT COUNT(m) FROM MovimientoCaja m
                    WHERE m.caja.id_caja = :idCaja
                    """)
    Page<MovimientoCaja> findByCaja(@Param("idCaja") Long idCaja, Pageable pageable);
}
