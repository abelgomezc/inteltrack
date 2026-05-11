package com.inteltrack.timeline.service;

import com.inteltrack.timeline.dto.CorrelacionTemporal;
import com.inteltrack.timeline.dto.TimelineResponse;
import com.inteltrack.timeline.entity.EventoTimeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TimelineService {

    // CRUD básico
    TimelineResponse crear(EventoTimeline evento);
    TimelineResponse actualizar(Long id, EventoTimeline evento);
    void eliminar(Long id);
    TimelineResponse obtenerPorId(Long id);

    // Consultas por entidad
    List<TimelineResponse> obtenerPorCaso(Long idCaso);
    List<TimelineResponse> obtenerPorPersona(Long idPersona);
    List<TimelineResponse> obtenerPorEmpresa(Long idEmpresa);
    List<TimelineResponse> obtenerPorVehiculo(Long idVehiculo);

    // Consultas por fecha
    List<TimelineResponse> obtenerPorRangoFechas(LocalDateTime desde, LocalDateTime hasta);
    List<TimelineResponse> obtenerPorPersonaYFechas(Long idPersona, LocalDateTime desde, LocalDateTime hasta);
    List<TimelineResponse> obtenerPorCasoYFechas(Long idCaso, LocalDateTime desde, LocalDateTime hasta);

    // Búsqueda
    Page<TimelineResponse> buscar(String termino, Pageable pageable);
    Page<TimelineResponse> obtenerPorTipoEvento(EventoTimeline.TipoEvento tipo, Pageable pageable);

    // Eventos geográficos
    List<TimelineResponse> obtenerEventosConUbicacion(LocalDateTime desde, LocalDateTime hasta);
    List<TimelineResponse> obtenerEventosCercanos(Double latitud, Double longitud, Double radioKm);

    // Análisis de correlación temporal
    CorrelacionTemporal analizarCorrelacion(List<Long> idsPersonas, LocalDateTime desde, LocalDateTime hasta);
    CorrelacionTemporal analizarCorrelacionCaso(Long idCaso, LocalDateTime desde, LocalDateTime hasta);

    // Estadísticas
    Map<String, Long> obtenerEstadisticasPorTipo();
    Long contarEventosPersona(Long idPersona);
    Long contarEventosCaso(Long idCaso);

    // Verificación
    TimelineResponse verificarEvento(Long id, String verificadoPor);

    // Datos demo
    void generarDatosDemo(int cantidadEventos);
}
