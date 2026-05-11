package com.inteltrack.timeline.repository;

import com.inteltrack.timeline.entity.EventoTimeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventoTimelineRepository extends JpaRepository<EventoTimeline, Long> {

    // Por caso
    List<EventoTimeline> findByIdCasoOrderByFechaEventoAsc(Long idCaso);

    Page<EventoTimeline> findByIdCaso(Long idCaso, Pageable pageable);

    // Por persona
    List<EventoTimeline> findByIdPersonaOrderByFechaEventoAsc(Long idPersona);

    Page<EventoTimeline> findByIdPersona(Long idPersona, Pageable pageable);

    // Por empresa
    List<EventoTimeline> findByIdEmpresaOrderByFechaEventoAsc(Long idEmpresa);

    // Por vehículo
    List<EventoTimeline> findByIdVehiculoOrderByFechaEventoAsc(Long idVehiculo);

    // Por tipo de evento
    List<EventoTimeline> findByTipoEventoOrderByFechaEventoDesc(EventoTimeline.TipoEvento tipoEvento);

    Page<EventoTimeline> findByTipoEvento(EventoTimeline.TipoEvento tipoEvento, Pageable pageable);

    // Por rango de fechas
    @Query("SELECT e FROM EventoTimeline e WHERE e.fechaEvento BETWEEN :desde AND :hasta ORDER BY e.fechaEvento ASC")
    List<EventoTimeline> findByRangoFechas(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Por rango de fechas y persona
    @Query("SELECT e FROM EventoTimeline e WHERE e.idPersona = :idPersona " +
           "AND e.fechaEvento BETWEEN :desde AND :hasta ORDER BY e.fechaEvento ASC")
    List<EventoTimeline> findByPersonaAndRangoFechas(
            @Param("idPersona") Long idPersona,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Por rango de fechas y caso
    @Query("SELECT e FROM EventoTimeline e WHERE e.idCaso = :idCaso " +
           "AND e.fechaEvento BETWEEN :desde AND :hasta ORDER BY e.fechaEvento ASC")
    List<EventoTimeline> findByCasoAndRangoFechas(
            @Param("idCaso") Long idCaso,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Eventos con ubicación (para mapa)
    @Query("SELECT e FROM EventoTimeline e WHERE e.latitud IS NOT NULL AND e.longitud IS NOT NULL " +
           "AND e.fechaEvento BETWEEN :desde AND :hasta ORDER BY e.fechaEvento ASC")
    List<EventoTimeline> findEventosConUbicacion(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Eventos por importancia
    List<EventoTimeline> findByImportanciaOrderByFechaEventoDesc(com.inteltrack.objetivo.entity.NivelRiesgo importancia);

    // Eventos verificados
    List<EventoTimeline> findByVerificadoTrueOrderByFechaEventoDesc();

    // Búsqueda por texto
    @Query("SELECT e FROM EventoTimeline e WHERE " +
           "LOWER(e.titulo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(e.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(e.ubicacion) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "ORDER BY e.fechaEvento DESC")
    Page<EventoTimeline> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    // Eventos cercanos a una ubicación
    @Query(value = "SELECT * FROM eventos_timeline " +
           "WHERE latitud IS NOT NULL AND longitud IS NOT NULL " +
           "AND (6371 * acos(cos(radians(:lat)) * cos(radians(latitud)) * " +
           "cos(radians(longitud) - radians(:lon)) + sin(radians(:lat)) * sin(radians(latitud)))) < :radioKm " +
           "ORDER BY fecha_evento DESC", nativeQuery = true)
    List<EventoTimeline> findEventosCercanos(
            @Param("lat") Double latitud,
            @Param("lon") Double longitud,
            @Param("radioKm") Double radioKm
    );

    // Correlación temporal - eventos de múltiples personas en ventana de tiempo
    @Query("SELECT e FROM EventoTimeline e WHERE e.idPersona IN :idsPersonas " +
           "AND e.fechaEvento BETWEEN :desde AND :hasta ORDER BY e.fechaEvento ASC")
    List<EventoTimeline> findEventosCorrelacionados(
            @Param("idsPersonas") List<Long> idsPersonas,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Estadísticas
    @Query("SELECT e.tipoEvento, COUNT(e) FROM EventoTimeline e GROUP BY e.tipoEvento")
    List<Object[]> contarPorTipoEvento();

    @Query("SELECT COUNT(e) FROM EventoTimeline e WHERE e.idPersona = :idPersona")
    Long countByIdPersona(@Param("idPersona") Long idPersona);

    @Query("SELECT COUNT(e) FROM EventoTimeline e WHERE e.idCaso = :idCaso")
    Long countByIdCaso(@Param("idCaso") Long idCaso);
}
