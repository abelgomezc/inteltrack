package com.inteltrack.busqueda.controller;

import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.BusquedaRequest;
import com.inteltrack.busqueda.dto.EventoBusqueda;
import com.inteltrack.busqueda.dto.ResumenBusqueda;
import com.inteltrack.busqueda.service.BusquedaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controlador REST para búsquedas OSINT.
 * Soporta búsqueda con streaming (SSE) y búsqueda síncrona.
 */
@RestController
@RequestMapping("/api/v1/busqueda")
@RequiredArgsConstructor
@Slf4j
public class BusquedaController {

    private final BusquedaService busquedaService;

    /**
     * Búsqueda OSINT con Server-Sent Events (SSE).
     * Los resultados se envían en tiempo real mientras se procesan las fuentes.
     *
     * Ejemplo de uso con EventSource en JavaScript:
     * const eventSource = new EventSource('/api/v1/busqueda/stream?termino=ejemplo');
     * eventSource.onmessage = (event) => console.log(JSON.parse(event.data));
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public Flux<EventoBusqueda> buscarConStreaming(
            @Valid @RequestBody BusquedaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        String usuario = userDetails != null ? userDetails.getUsername() : "anonimo";
        log.info("POST /api/v1/busqueda/stream - Usuario: {}, Término: '{}'", usuario, request.termino());
        return busquedaService.buscarConStreaming(request, usuario);
    }

    /**
     * Búsqueda OSINT síncrona.
     * Espera a que todas las fuentes completen y devuelve todos los resultados.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<ResumenBusqueda> buscar(
            @Valid @RequestBody BusquedaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        String usuario = userDetails != null ? userDetails.getUsername() : "anonimo";
        log.info("POST /api/v1/busqueda - Usuario: {}, Término: '{}'", usuario, request.termino());
        ResumenBusqueda resumen = busquedaService.buscarSincrono(request, usuario);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Búsqueda rápida por término (GET para facilitar pruebas).
     */
    @GetMapping("/rapida")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<ResumenBusqueda> busquedaRapida(
            @RequestParam String q,
            @RequestParam(required = false) TipoBusqueda tipo,
            @RequestParam(required = false, defaultValue = "50") Integer limite,
            @AuthenticationPrincipal UserDetails userDetails) {
        String usuario = userDetails != null ? userDetails.getUsername() : "anonimo";
        log.info("GET /api/v1/busqueda/rapida?q={}", q);

        BusquedaRequest request = new BusquedaRequest(
                q,
                tipo != null ? tipo : TipoBusqueda.GENERAL,
                null,
                true,
                limite,
                0.3,
                null,
                null
        );

        ResumenBusqueda resumen = busquedaService.buscarSincrono(request, usuario);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Obtiene una búsqueda por su ID.
     */
    @GetMapping("/{idBusqueda}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<ResumenBusqueda> obtenerBusqueda(@PathVariable String idBusqueda) {
        log.info("GET /api/v1/busqueda/{}", idBusqueda);
        ResumenBusqueda resumen = busquedaService.obtenerBusqueda(idBusqueda);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Lista el historial de búsquedas del usuario autenticado.
     */
    @GetMapping("/historial")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Page<ResumenBusqueda>> listarHistorial(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20, sort = "fechaInicio", direction = Sort.Direction.DESC) Pageable pageable) {
        String usuario = userDetails != null ? userDetails.getUsername() : "anonimo";
        log.info("GET /api/v1/busqueda/historial - Usuario: {}", usuario);
        Page<ResumenBusqueda> historial = busquedaService.listarHistorial(usuario, pageable);
        return ResponseEntity.ok(historial);
    }

    /**
     * Busca en el historial de búsquedas.
     */
    @GetMapping("/historial/buscar")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Page<ResumenBusqueda>> buscarEnHistorial(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("GET /api/v1/busqueda/historial/buscar?q={}", q);
        Page<ResumenBusqueda> resultados = busquedaService.buscarEnHistorial(q, pageable);
        return ResponseEntity.ok(resultados);
    }

    /**
     * Elimina una búsqueda del historial.
     */
    @DeleteMapping("/{idBusqueda}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Void> eliminarBusqueda(@PathVariable String idBusqueda) {
        log.info("DELETE /api/v1/busqueda/{}", idBusqueda);
        busquedaService.eliminarBusqueda(idBusqueda);
        return ResponseEntity.noContent().build();
    }

    // ==================== Información de Fuentes ====================

    /**
     * Lista todas las fuentes de búsqueda disponibles.
     */
    @GetMapping("/fuentes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<List<Map<String, Object>>> listarFuentes() {
        log.info("GET /api/v1/busqueda/fuentes");
        List<Map<String, Object>> fuentes = busquedaService.obtenerFuentesDisponibles();
        return ResponseEntity.ok(fuentes);
    }

    /**
     * Obtiene las fuentes que soportan un tipo de búsqueda específico.
     */
    @GetMapping("/fuentes/tipo/{tipoBusqueda}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<Set<TipoFuente>> obtenerFuentesPorTipo(@PathVariable TipoBusqueda tipoBusqueda) {
        log.info("GET /api/v1/busqueda/fuentes/tipo/{}", tipoBusqueda);
        Set<TipoFuente> fuentes = busquedaService.obtenerFuentesPorTipoBusqueda(tipoBusqueda);
        return ResponseEntity.ok(fuentes);
    }

    /**
     * Lista los tipos de búsqueda disponibles.
     */
    @GetMapping("/tipos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR', 'ANALISTA')")
    public ResponseEntity<TipoBusqueda[]> listarTiposBusqueda() {
        log.info("GET /api/v1/busqueda/tipos");
        return ResponseEntity.ok(TipoBusqueda.values());
    }

    // ==================== Estadísticas ====================

    /**
     * Obtiene estadísticas de búsquedas.
     */
    @GetMapping("/estadisticas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'SUPERVISOR')")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("GET /api/v1/busqueda/estadisticas");
        Map<String, Object> stats = busquedaService.obtenerEstadisticas();
        return ResponseEntity.ok(stats);
    }
}
