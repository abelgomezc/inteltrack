package com.inteltrack.investigacion.repository;

import com.inteltrack.investigacion.entity.Investigacion;
import com.inteltrack.investigacion.entity.Investigacion.EstadoInvestigacion;
import com.inteltrack.investigacion.entity.Investigacion.PrioridadInvestigacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestigacionRepository extends JpaRepository<Investigacion, Long> {

    Optional<Investigacion> findByCodigo(String codigo);

    Page<Investigacion> findByEstado(EstadoInvestigacion estado, Pageable pageable);

    Page<Investigacion> findByPrioridad(PrioridadInvestigacion prioridad, Pageable pageable);

    @Query("SELECT i FROM Investigacion i WHERE i.estado IN ('ACTIVO', 'EN_INVESTIGACION', 'ABIERTA', 'EN_ANALISIS')")
    List<Investigacion> findInvestigacionesActivas();

    @Query("SELECT i FROM Investigacion i WHERE i.prioridad IN ('ALTO', 'CRITICO') " +
           "AND i.estado IN ('ACTIVO', 'EN_INVESTIGACION', 'ABIERTA', 'EN_ANALISIS') ORDER BY i.prioridad DESC")
    List<Investigacion> findInvestigacionesPrioritarias();

    @Query("SELECT i FROM Investigacion i WHERE " +
           "LOWER(i.titulo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(i.codigo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(i.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(i.liderInvestigacion) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<Investigacion> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT i FROM Investigacion i WHERE i.idCasoRelacionado = :casoId")
    List<Investigacion> findByCasoId(@Param("casoId") Long casoId);

    @Query("SELECT COUNT(i) FROM Investigacion i WHERE i.estado IN ('ACTIVO', 'EN_INVESTIGACION', 'ABIERTA', 'EN_ANALISIS')")
    long contarInvestigacionesActivas();

    @Query("SELECT i.estado, COUNT(i) FROM Investigacion i GROUP BY i.estado")
    List<Object[]> contarPorEstado();

    @Query("SELECT i.prioridad, COUNT(i) FROM Investigacion i GROUP BY i.prioridad")
    List<Object[]> contarPorPrioridad();

    @Query("SELECT i FROM Investigacion i WHERE " +
           "(:estado IS NULL OR i.estado = :estado) AND " +
           "(:prioridad IS NULL OR i.prioridad = :prioridad)")
    Page<Investigacion> findByFiltros(
            @Param("estado") EstadoInvestigacion estado,
            @Param("prioridad") PrioridadInvestigacion prioridad,
            Pageable pageable);
}
