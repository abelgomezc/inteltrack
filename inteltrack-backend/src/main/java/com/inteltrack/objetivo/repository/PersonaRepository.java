package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.entity.Persona;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con personas.
 */
@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByCedula(String cedula);

    Optional<Persona> findByPasaporte(String pasaporte);

    boolean existsByCedula(String cedula);

    boolean existsByPasaporte(String pasaporte);

    Page<Persona> findByNivelRiesgo(NivelRiesgo nivelRiesgo, Pageable pageable);

    Page<Persona> findByEsBuscadoTrue(Pageable pageable);

    Page<Persona> findByTieneAntecedentesTrue(Pageable pageable);

    @Query("SELECT p FROM Persona p WHERE " +
           "LOWER(p.nombres) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.apellidos) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.alias) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "p.cedula LIKE CONCAT('%', :termino, '%') OR " +
           "p.correo LIKE CONCAT('%', :termino, '%') OR " +
           "p.telefono LIKE CONCAT('%', :termino, '%')")
    Page<Persona> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT p FROM Persona p WHERE p.nivelRiesgo IN ('ALTO', 'CRITICO') ORDER BY p.puntuacionRiesgo DESC")
    List<Persona> findPersonasAltoRiesgo();

    @Query("SELECT p FROM Persona p WHERE p.ciudad = :ciudad")
    Page<Persona> findByCiudad(@Param("ciudad") String ciudad, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Persona p WHERE p.nivelRiesgo = :nivel")
    long contarPorNivelRiesgo(@Param("nivel") NivelRiesgo nivel);

    @Query("SELECT COUNT(p) FROM Persona p WHERE p.esBuscado = true")
    long contarBuscados();

    @Query(value = "SELECT * FROM fn_buscar_persona(:termino)", nativeQuery = true)
    List<Object[]> buscarConRelevancia(@Param("termino") String termino);
}
