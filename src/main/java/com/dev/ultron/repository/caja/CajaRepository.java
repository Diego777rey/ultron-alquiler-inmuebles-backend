package com.dev.ultron.repository.caja;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.caja.Caja;

import jakarta.persistence.LockModeType;

@Repository
public interface CajaRepository extends JpaRepository<Caja, Long> {

    Optional<Caja> findByNombreIgnoreCase(String nombre);

    List<Caja> findAllByOrderByNombreAsc();

    Page<Caja> findAllByOrderByNombreAsc(Pageable pageable);

    List<Caja> findByEstadoTrueOrderByNombreAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Caja c WHERE c.id_caja = :id")
    Optional<Caja> findLockedById(@Param("id") Long id);
}
