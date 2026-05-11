package com.inteltrack.riesgo.repository;

import com.inteltrack.riesgo.entity.AlertaRiesgo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertaRiesgoRepository extends JpaRepository<AlertaRiesgo, Long> {

    List<AlertaRiesgo> findByIdPersonaOrderByFechaGeneracionDesc(Long idPersona);

    List<AlertaRiesgo> findByIdCasoOrderByFechaGeneracionDesc(Long idCaso);

    List<AlertaRiesgo> findByActivaTrueOrderByFechaGeneracionDesc();

    Page<AlertaRiesgo> findByActivaTrue(Pageable pageable);

    List<AlertaRiesgo> findByIdPersonaAndActivaTrueOrderByFechaGeneracionDesc(Long idPersona);

    @Query("SELECT a FROM AlertaRiesgo a WHERE a.severidad IN :severidades AND a.activa = true " +
           "ORDER BY a.fechaGeneracion DESC")
    List<AlertaRiesgo> findBySeveridadesActivas(@Param("severidades") List<AlertaRiesgo.Severidad> severidades);

    @Query("SELECT a FROM AlertaRiesgo a WHERE a.tipoAlerta = :tipo AND a.activa = true " +
           "ORDER BY a.fechaGeneracion DESC")
    List<AlertaRiesgo> findByTipoActivas(@Param("tipo") AlertaRiesgo.TipoAlerta tipo);

    @Query("SELECT a FROM AlertaRiesgo a WHERE a.fechaGeneracion >= :desde " +
           "ORDER BY a.fechaGeneracion DESC")
    List<AlertaRiesgo> findRecientes(@Param("desde") LocalDateTime desde);

    @Query("SELECT a.severidad, COUNT(a) FROM AlertaRiesgo a WHERE a.activa = true GROUP BY a.severidad")
    List<Object[]> contarActivasPorSeveridad();

    @Query("SELECT a.tipoAlerta, COUNT(a) FROM AlertaRiesgo a WHERE a.activa = true GROUP BY a.tipoAlerta")
    List<Object[]> contarActivasPorTipo();

    @Query("SELECT COUNT(a) FROM AlertaRiesgo a WHERE a.idPersona = :idPersona AND a.activa = true")
    Long contarActivasPorPersona(@Param("idPersona") Long idPersona);
}
