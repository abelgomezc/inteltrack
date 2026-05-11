package com.inteltrack.busqueda.repository;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.entity.HistorialBusqueda;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para historial de búsquedas OSINT.
 */
@Repository
public interface HistorialBusquedaRepository extends JpaRepository<HistorialBusqueda, Long> {

    Optional<HistorialBusqueda> findByIdBusqueda(String idBusqueda);

    Page<HistorialBusqueda> findByUsuario(String usuario, Pageable pageable);

    Page<HistorialBusqueda> findByTipoBusqueda(TipoBusqueda tipoBusqueda, Pageable pageable);

    @Query("SELECT h FROM HistorialBusqueda h WHERE h.fechaInicio BETWEEN :desde AND :hasta")
    Page<HistorialBusqueda> findByRangoFechas(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);

    @Query("SELECT h FROM HistorialBusqueda h WHERE h.idInvestigacion = :idInvestigacion")
    List<HistorialBusqueda> findByInvestigacion(@Param("idInvestigacion") Long idInvestigacion);

    @Query("SELECT h FROM HistorialBusqueda h WHERE " +
           "LOWER(h.termino) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<HistorialBusqueda> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT COUNT(h) FROM HistorialBusqueda h WHERE h.usuario = :usuario")
    long countByUsuario(@Param("usuario") String usuario);

    @Query("SELECT h.tipoBusqueda, COUNT(h) FROM HistorialBusqueda h GROUP BY h.tipoBusqueda")
    List<Object[]> countByTipoBusqueda();

    @Query("SELECT AVG(h.duracionMs) FROM HistorialBusqueda h WHERE h.duracionMs IS NOT NULL")
    Double promedioDuracion();

    @Query("SELECT SUM(h.totalResultados) FROM HistorialBusqueda h")
    Long totalResultadosGlobal();
}
