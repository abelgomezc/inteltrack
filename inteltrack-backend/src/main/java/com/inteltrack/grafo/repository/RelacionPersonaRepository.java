package com.inteltrack.grafo.repository;

import com.inteltrack.grafo.entity.RelacionPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RelacionPersonaRepository extends JpaRepository<RelacionPersona, Long> {

    /**
     * Obtiene todas las relaciones donde la persona es parte A o B.
     */
    @Query("SELECT r FROM RelacionPersona r WHERE r.idPersonaA = :personaId OR r.idPersonaB = :personaId")
    List<RelacionPersona> findByPersonaId(@Param("personaId") Long personaId);

    /**
     * Obtiene relaciones directas entre dos personas.
     */
    @Query("SELECT r FROM RelacionPersona r WHERE " +
           "(r.idPersonaA = :personaA AND r.idPersonaB = :personaB) OR " +
           "(r.idPersonaA = :personaB AND r.idPersonaB = :personaA)")
    List<RelacionPersona> findByPersonas(@Param("personaA") Long personaA, @Param("personaB") Long personaB);

    /**
     * Cuenta total de relaciones.
     */
    @Query("SELECT COUNT(r) FROM RelacionPersona r")
    long contarRelaciones();

    /**
     * Obtiene IDs de personas relacionadas (primer nivel).
     */
    @Query("SELECT DISTINCT CASE WHEN r.idPersonaA = :personaId THEN r.idPersonaB ELSE r.idPersonaA END " +
           "FROM RelacionPersona r WHERE r.idPersonaA = :personaId OR r.idPersonaB = :personaId")
    List<Long> findPersonasRelacionadas(@Param("personaId") Long personaId);

    /**
     * Busca relaciones por tipo.
     */
    List<RelacionPersona> findByTipoRelacion(RelacionPersona.TipoRelacion tipoRelacion);
}
