package com.inteltrack.investigacion.repository;

import com.inteltrack.investigacion.entity.Caso;
import com.inteltrack.investigacion.entity.Caso.CategoriaCaso;
import com.inteltrack.investigacion.entity.Caso.EstadoCaso;
import com.inteltrack.investigacion.entity.Caso.PrioridadCaso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CasoRepository extends JpaRepository<Caso, Long> {

    Optional<Caso> findByNumeroCaso(String numeroCaso);

    boolean existsByNumeroCaso(String numeroCaso);

    List<Caso> findByEstado(EstadoCaso estado);

    List<Caso> findByNivelPrioridad(PrioridadCaso nivelPrioridad);

    List<Caso> findByCategoria(CategoriaCaso categoria);

    List<Caso> findByCiudad(String ciudad);

    List<Caso> findByFiscalAsignado(String fiscalAsignado);

    @Query("SELECT c FROM Caso c WHERE c.estado NOT IN ('CERRADO', 'ARCHIVADO')")
    List<Caso> findCasosActivos();

    @Query("SELECT c FROM Caso c WHERE c.nivelPrioridad IN ('ALTA', 'CRITICA') AND c.estado NOT IN ('CERRADO', 'ARCHIVADO')")
    List<Caso> findCasosPrioritarios();

    @Query("SELECT c FROM Caso c WHERE " +
           "LOWER(c.titulo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(c.numeroCaso) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<Caso> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT c FROM Caso c WHERE c.fechaInicio BETWEEN :inicio AND :fin")
    List<Caso> findByRangoFechas(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("SELECT c.estado, COUNT(c) FROM Caso c GROUP BY c.estado")
    List<Object[]> contarPorEstado();

    @Query("SELECT c.tipoDelito, COUNT(c) FROM Caso c WHERE c.tipoDelito IS NOT NULL GROUP BY c.tipoDelito")
    List<Object[]> contarPorTipoDelito();

    @Query("SELECT c.nivelPrioridad, COUNT(c) FROM Caso c GROUP BY c.nivelPrioridad")
    List<Object[]> contarPorPrioridad();

    @Query("SELECT c.categoria, COUNT(c) FROM Caso c GROUP BY c.categoria")
    List<Object[]> contarPorCategoria();

    @Query("SELECT COUNT(c) FROM Caso c WHERE c.estado NOT IN ('CERRADO', 'ARCHIVADO')")
    long contarCasosActivos();

    Page<Caso> findByEstado(EstadoCaso estado, Pageable pageable);

    Page<Caso> findByEstadoAndNivelPrioridad(EstadoCaso estado, PrioridadCaso nivelPrioridad, Pageable pageable);

    Page<Caso> findByCategoria(CategoriaCaso categoria, Pageable pageable);
}
