package com.dev.ultron.repository.personas;

import com.dev.ultron.domain.personas.Propietario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PropietarioRepository extends JpaRepository<Propietario, Long> {

    @Query("""
            SELECT p FROM Propietario p
            JOIN FETCH p.persona pe
            WHERE UPPER(pe.documento) IN :documentos
                OR UPPER(p.ruc) IN :documentos
                OR p.ruc LIKE :prefijoRuc
            ORDER BY p.id_propietario
            """)
    List<Propietario> buscarPorDocumentoORuc(
            @Param("documentos") Collection<String> documentos,
            @Param("prefijoRuc") String prefijoRuc);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Propietario p WHERE p.persona.documento = :documento")
    boolean existsByPersonaDocumento(@Param("documento") String documento);

    @Query(
            value = """
                    SELECT p FROM Propietario p
                    JOIN FETCH p.persona pe
                    WHERE LOWER(pe.nombre) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(pe.apellido) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(CONCAT(pe.nombre, ' ', pe.apellido)) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(pe.documento) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(p.ruc) LIKE LOWER(CONCAT('%', :filter, '%'))
                    ORDER BY p.id_propietario DESC
                    """,
            countQuery = """
                    SELECT COUNT(p) FROM Propietario p
                    JOIN p.persona pe
                    WHERE LOWER(pe.nombre) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(pe.apellido) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(CONCAT(pe.nombre, ' ', pe.apellido)) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(pe.documento) LIKE LOWER(CONCAT('%', :filter, '%'))
                        OR LOWER(p.ruc) LIKE LOWER(CONCAT('%', :filter, '%'))
                    """)
    Page<Propietario> search(@Param("filter") String filter, Pageable pageable);

    @Query(
            value = "SELECT p FROM Propietario p JOIN FETCH p.persona ORDER BY p.id_propietario DESC",
            countQuery = "SELECT COUNT(p) FROM Propietario p")
    Page<Propietario> findRecientes(Pageable pageable);

    @Query("""
            SELECT p FROM Propietario p
            JOIN FETCH p.persona
            WHERE p.id_propietario = :id
            """)
    Optional<Propietario> findConPersona(@Param("id") Long id);
}
