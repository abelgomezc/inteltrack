package com.inteltrack.riesgo.repository;

import com.inteltrack.riesgo.entity.PerfilRiesgo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PerfilRiesgoRepository extends JpaRepository<PerfilRiesgo, Long> {

    Optional<PerfilRiesgo> findByIdPersona(Long idPersona);

    List<PerfilRiesgo> findByNivelRiesgoOrderByPuntuacionRiesgoDesc(PerfilRiesgo.NivelRiesgo nivelRiesgo);

    Page<PerfilRiesgo> findByNivelRiesgo(PerfilRiesgo.NivelRiesgo nivelRiesgo, Pageable pageable);

    @Query("SELECT p FROM PerfilRiesgo p WHERE p.puntuacionRiesgo >= :minimo ORDER BY p.puntuacionRiesgo DESC")
    List<PerfilRiesgo> findByPuntuacionMinima(@Param("minimo") Double minimo);

    @Query("SELECT p FROM PerfilRiesgo p WHERE p.nivelRiesgo IN :niveles ORDER BY p.puntuacionRiesgo DESC")
    List<PerfilRiesgo> findByNivelesAltos(@Param("niveles") List<PerfilRiesgo.NivelRiesgo> niveles);

    @Query("SELECT p FROM PerfilRiesgo p WHERE p.tendencia = :tendencia ORDER BY p.puntuacionRiesgo DESC")
    List<PerfilRiesgo> findByTendencia(@Param("tendencia") PerfilRiesgo.Tendencia tendencia);

    @Query("SELECT p FROM PerfilRiesgo p ORDER BY p.puntuacionRiesgo DESC")
    Page<PerfilRiesgo> findAllOrdenadoPorRiesgo(Pageable pageable);

    @Query("SELECT AVG(p.puntuacionRiesgo) FROM PerfilRiesgo p")
    Double calcularPromedioGeneral();

    @Query("SELECT p.nivelRiesgo, COUNT(p) FROM PerfilRiesgo p GROUP BY p.nivelRiesgo")
    List<Object[]> contarPorNivelRiesgo();

    @Query("SELECT COUNT(p) FROM PerfilRiesgo p WHERE p.puntuacionRiesgo < :puntuacion")
    Long contarConPuntuacionMenor(@Param("puntuacion") Double puntuacion);

    @Query("SELECT COUNT(p) FROM PerfilRiesgo p")
    Long contarTotal();
}
