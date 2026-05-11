package com.inteltrack.busqueda.service;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.BusquedaRequest;
import com.inteltrack.busqueda.dto.EventoBusqueda;
import com.inteltrack.busqueda.dto.ResumenBusqueda;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servicio para búsquedas OSINT con soporte SSE.
 */
public interface BusquedaService {

    /**
     * Ejecuta una búsqueda OSINT con streaming de resultados via SSE.
     *
     * @param request Parámetros de búsqueda
     * @param usuario Usuario que realiza la búsqueda
     * @return Flux de eventos de búsqueda (SSE)
     */
    Flux<EventoBusqueda> buscarConStreaming(BusquedaRequest request, String usuario);

    /**
     * Ejecuta una búsqueda OSINT síncrona (espera todos los resultados).
     *
     * @param request Parámetros de búsqueda
     * @param usuario Usuario que realiza la búsqueda
     * @return Resumen completo de la búsqueda
     */
    ResumenBusqueda buscarSincrono(BusquedaRequest request, String usuario);

    /**
     * Obtiene el resumen de una búsqueda por su ID.
     */
    ResumenBusqueda obtenerBusqueda(String idBusqueda);

    /**
     * Lista el historial de búsquedas del usuario.
     */
    Page<ResumenBusqueda> listarHistorial(String usuario, Pageable pageable);

    /**
     * Busca en el historial por término.
     */
    Page<ResumenBusqueda> buscarEnHistorial(String termino, Pageable pageable);

    /**
     * Obtiene las fuentes disponibles.
     */
    List<Map<String, Object>> obtenerFuentesDisponibles();

    /**
     * Obtiene las fuentes que soportan un tipo de búsqueda.
     */
    Set<TipoFuente> obtenerFuentesPorTipoBusqueda(TipoBusqueda tipoBusqueda);

    /**
     * Estadísticas de búsquedas.
     */
    Map<String, Object> obtenerEstadisticas();

    /**
     * Elimina una búsqueda del historial.
     */
    void eliminarBusqueda(String idBusqueda);
}
