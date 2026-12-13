package com.dev.ultron.repository.inmuebles;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.ultron.domain.inmuebles.Cobro;

@Repository
public interface CobroRepository extends JpaRepository<Cobro, Long> {
}
