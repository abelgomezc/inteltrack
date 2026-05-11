package com.inteltrack.busqueda.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.*;
import com.inteltrack.busqueda.entity.HistorialBusqueda;
import com.inteltrack.busqueda.repository.HistorialBusquedaRepository;
import com.inteltrack.busqueda.service.BusquedaService;
import com.inteltrack.config.exception.BusquedaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de búsqueda OSINT con SSE.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BusquedaServiceImpl implements BusquedaService {

    private final List<FuenteBusqueda> fuentes;
    private final HistorialBusquedaRepository historialRepository;
    private final ObjectMapper objectMapper;

    // Cache de búsquedas en progreso
    private final Map<String, ResumenBusqueda> busquedasEnProgreso = new ConcurrentHashMap<>();

    @Override
    public Flux<EventoBusqueda> buscarConStreaming(BusquedaRequest request, String usuario) {
        String idBusqueda = UUID.randomUUID().toString();
        LocalDateTime inicio = LocalDateTime.now();

        log.info("Iniciando búsqueda OSINT [{}] - Término: '{}', Tipo: {}, Usuario: {}",
                idBusqueda, request.termino(), request.tipoBusqueda(), usuario);

        // Filtrar fuentes aplicables
        List<FuenteBusqueda> fuentesAplicables = obtenerFuentesAplicables(request);
        int totalFuentes = fuentesAplicables.size();

        if (totalFuentes == 0) {
            return Flux.just(crearEventoError(idBusqueda, "No hay fuentes disponibles para este tipo de búsqueda"));
        }

        // Sink para emitir eventos
        Sinks.Many<EventoBusqueda> sink = Sinks.many().multicast().onBackpressureBuffer();

        // Contadores atómicos
        AtomicInteger fuentesProcesadas = new AtomicInteger(0);
        AtomicInteger resultadosEncontrados = new AtomicInteger(0);
        List<ResultadoBusqueda> todosResultados = Collections.synchronizedList(new ArrayList<>());
        Map<TipoFuente, Integer> resultadosPorFuente = new ConcurrentHashMap<>();
        Map<TipoFuente, String> erroresPorFuente = new ConcurrentHashMap<>();

        // Emitir evento de inicio
        sink.tryEmitNext(EventoBusqueda.builder()
                .idBusqueda(idBusqueda)
                .tipo(EventoBusqueda.TipoEvento.INICIO)
                .mensaje("Iniciando búsqueda en " + totalFuentes + " fuentes")
                .progreso(0)
                .totalFuentes(totalFuentes)
                .fuentesProcesadas(0)
                .resultadosEncontrados(0)
                .tiempoTranscurridoMs(0L)
                .timestamp(LocalDateTime.now())
                .build());

        // Procesar cada fuente en paralelo
        int finalTotalFuentes = totalFuentes;
        Flux.fromIterable(fuentesAplicables)
                .parallel()
                .runOn(Schedulers.boundedElastic())
                .flatMap(fuente -> procesarFuente(fuente, request, idBusqueda, sink,
                        fuentesProcesadas, resultadosEncontrados, todosResultados,
                        resultadosPorFuente, erroresPorFuente, finalTotalFuentes, inicio))
                .sequential()
                .doOnComplete(() -> {
                    // Evento de completado
                    long duracion = Duration.between(inicio, LocalDateTime.now()).toMillis();

                    sink.tryEmitNext(EventoBusqueda.builder()
                            .idBusqueda(idBusqueda)
                            .tipo(EventoBusqueda.TipoEvento.COMPLETADO)
                            .mensaje("Búsqueda completada: " + resultadosEncontrados.get() + " resultados")
                            .progreso(100)
                            .totalFuentes(finalTotalFuentes)
                            .fuentesProcesadas(fuentesProcesadas.get())
                            .resultadosEncontrados(resultadosEncontrados.get())
                            .tiempoTranscurridoMs(duracion)
                            .timestamp(LocalDateTime.now())
                            .build());

                    sink.tryEmitComplete();

                    // Guardar en historial
                    guardarHistorial(idBusqueda, request, usuario, inicio,
                            todosResultados, resultadosPorFuente, erroresPorFuente, duracion);
                })
                .doOnError(error -> {
                    log.error("Error en búsqueda [{}]: {}", idBusqueda, error.getMessage());
                    sink.tryEmitNext(crearEventoError(idBusqueda, error.getMessage()));
                    sink.tryEmitComplete();
                })
                .subscribe();

        return sink.asFlux();
    }

    private Flux<ResultadoBusqueda> procesarFuente(
            FuenteBusqueda fuente,
            BusquedaRequest request,
            String idBusqueda,
            Sinks.Many<EventoBusqueda> sink,
            AtomicInteger fuentesProcesadas,
            AtomicInteger resultadosEncontrados,
            List<ResultadoBusqueda> todosResultados,
            Map<TipoFuente, Integer> resultadosPorFuente,
            Map<TipoFuente, String> erroresPorFuente,
            int totalFuentes,
            LocalDateTime inicio) {

        return Flux.defer(() -> {
            // Evento: fuente iniciada
            sink.tryEmitNext(EventoBusqueda.builder()
                    .idBusqueda(idBusqueda)
                    .tipo(EventoBusqueda.TipoEvento.FUENTE_INICIADA)
                    .fuente(fuente.getTipo())
                    .mensaje("Consultando: " + fuente.getNombre())
                    .progreso(calcularProgreso(fuentesProcesadas.get(), totalFuentes))
                    .totalFuentes(totalFuentes)
                    .fuentesProcesadas(fuentesProcesadas.get())
                    .resultadosEncontrados(resultadosEncontrados.get())
                    .tiempoTranscurridoMs(Duration.between(inicio, LocalDateTime.now()).toMillis())
                    .timestamp(LocalDateTime.now())
                    .build());

            try {
                int limite = request.limiteResultados() != null ? request.limiteResultados() : 100;
                TipoBusqueda tipo = request.tipoBusqueda() != null ? request.tipoBusqueda() : TipoBusqueda.GENERAL;

                List<ResultadoBusqueda> resultados = fuente.buscar(request.termino(), tipo, limite);

                // Filtrar por umbral de relevancia
                double umbral = request.umbralRelevancia() != null ? request.umbralRelevancia() : 0.3;
                resultados = resultados.stream()
                        .filter(r -> r.relevancia() >= umbral)
                        .collect(Collectors.toList());

                // Actualizar contadores
                resultadosPorFuente.put(fuente.getTipo(), resultados.size());
                resultadosEncontrados.addAndGet(resultados.size());
                todosResultados.addAll(resultados);
                fuentesProcesadas.incrementAndGet();

                // Emitir cada resultado
                for (ResultadoBusqueda resultado : resultados) {
                    sink.tryEmitNext(EventoBusqueda.builder()
                            .idBusqueda(idBusqueda)
                            .tipo(EventoBusqueda.TipoEvento.RESULTADO)
                            .fuente(fuente.getTipo())
                            .resultado(resultado)
                            .progreso(calcularProgreso(fuentesProcesadas.get(), totalFuentes))
                            .totalFuentes(totalFuentes)
                            .fuentesProcesadas(fuentesProcesadas.get())
                            .resultadosEncontrados(resultadosEncontrados.get())
                            .tiempoTranscurridoMs(Duration.between(inicio, LocalDateTime.now()).toMillis())
                            .timestamp(LocalDateTime.now())
                            .build());
                }

                // Evento: fuente completada
                sink.tryEmitNext(EventoBusqueda.builder()
                        .idBusqueda(idBusqueda)
                        .tipo(EventoBusqueda.TipoEvento.FUENTE_COMPLETADA)
                        .fuente(fuente.getTipo())
                        .mensaje(fuente.getNombre() + ": " + resultados.size() + " resultados")
                        .progreso(calcularProgreso(fuentesProcesadas.get(), totalFuentes))
                        .totalFuentes(totalFuentes)
                        .fuentesProcesadas(fuentesProcesadas.get())
                        .resultadosEncontrados(resultadosEncontrados.get())
                        .tiempoTranscurridoMs(Duration.between(inicio, LocalDateTime.now()).toMillis())
                        .timestamp(LocalDateTime.now())
                        .build());

                return Flux.fromIterable(resultados);

            } catch (Exception e) {
                log.error("Error en fuente {}: {}", fuente.getTipo(), e.getMessage());
                erroresPorFuente.put(fuente.getTipo(), e.getMessage());
                fuentesProcesadas.incrementAndGet();

                sink.tryEmitNext(EventoBusqueda.builder()
                        .idBusqueda(idBusqueda)
                        .tipo(EventoBusqueda.TipoEvento.FUENTE_ERROR)
                        .fuente(fuente.getTipo())
                        .mensaje("Error en " + fuente.getNombre() + ": " + e.getMessage())
                        .progreso(calcularProgreso(fuentesProcesadas.get(), totalFuentes))
                        .totalFuentes(totalFuentes)
                        .fuentesProcesadas(fuentesProcesadas.get())
                        .resultadosEncontrados(resultadosEncontrados.get())
                        .tiempoTranscurridoMs(Duration.between(inicio, LocalDateTime.now()).toMillis())
                        .timestamp(LocalDateTime.now())
                        .build());

                return Flux.empty();
            }
        });
    }

    @Override
    public ResumenBusqueda buscarSincrono(BusquedaRequest request, String usuario) {
        String idBusqueda = UUID.randomUUID().toString();
        LocalDateTime inicio = LocalDateTime.now();

        log.info("Búsqueda síncrona [{}] - Término: '{}'", idBusqueda, request.termino());

        List<FuenteBusqueda> fuentesAplicables = obtenerFuentesAplicables(request);
        List<ResultadoBusqueda> todosResultados = new ArrayList<>();
        Map<TipoFuente, Integer> resultadosPorFuente = new HashMap<>();
        Map<TipoFuente, String> erroresPorFuente = new HashMap<>();

        int limite = request.limiteResultados() != null ? request.limiteResultados() : 100;
        TipoBusqueda tipo = request.tipoBusqueda() != null ? request.tipoBusqueda() : TipoBusqueda.GENERAL;
        double umbral = request.umbralRelevancia() != null ? request.umbralRelevancia() : 0.3;

        for (FuenteBusqueda fuente : fuentesAplicables) {
            try {
                List<ResultadoBusqueda> resultados = fuente.buscar(request.termino(), tipo, limite)
                        .stream()
                        .filter(r -> r.relevancia() >= umbral)
                        .collect(Collectors.toList());

                resultadosPorFuente.put(fuente.getTipo(), resultados.size());
                todosResultados.addAll(resultados);
            } catch (Exception e) {
                log.error("Error en fuente {}: {}", fuente.getTipo(), e.getMessage());
                erroresPorFuente.put(fuente.getTipo(), e.getMessage());
            }
        }

        LocalDateTime fin = LocalDateTime.now();
        long duracion = Duration.between(inicio, fin).toMillis();

        // Ordenar por relevancia
        todosResultados.sort((a, b) -> Double.compare(b.relevancia(), a.relevancia()));

        ResumenBusqueda resumen = ResumenBusqueda.builder()
                .idBusqueda(idBusqueda)
                .termino(request.termino())
                .tipoBusqueda(tipo)
                .usuario(usuario)
                .fechaInicio(inicio)
                .fechaFin(fin)
                .duracionMs(duracion)
                .totalResultados(todosResultados.size())
                .resultadosPorFuente(resultadosPorFuente)
                .erroresPorFuente(erroresPorFuente)
                .resultados(todosResultados)
                .completado(true)
                .idInvestigacion(request.idInvestigacion())
                .build();

        // Guardar historial
        guardarHistorial(idBusqueda, request, usuario, inicio, todosResultados,
                resultadosPorFuente, erroresPorFuente, duracion);

        return resumen;
    }

    private List<FuenteBusqueda> obtenerFuentesAplicables(BusquedaRequest request) {
        TipoBusqueda tipo = request.tipoBusqueda() != null ? request.tipoBusqueda() : TipoBusqueda.GENERAL;
        boolean incluirExternas = request.incluirFuentesExternas() == null || request.incluirFuentesExternas();

        return fuentes.stream()
                .filter(FuenteBusqueda::estaDisponible)
                .filter(f -> f.getTiposBusquedaSoportados().contains(tipo) ||
                             f.getTiposBusquedaSoportados().contains(TipoBusqueda.GENERAL))
                .filter(f -> incluirExternas || !f.esFuenteExterna())
                .filter(f -> request.fuentes() == null || request.fuentes().contains(f.getTipo()))
                .sorted(Comparator.comparingInt(FuenteBusqueda::getPrioridad))
                .collect(Collectors.toList());
    }

    private void guardarHistorial(String idBusqueda, BusquedaRequest request, String usuario,
                                  LocalDateTime inicio, List<ResultadoBusqueda> resultados,
                                  Map<TipoFuente, Integer> resultadosPorFuente,
                                  Map<TipoFuente, String> errores, long duracion) {
        try {
            HistorialBusqueda historial = HistorialBusqueda.builder()
                    .idBusqueda(idBusqueda)
                    .termino(request.termino())
                    .tipoBusqueda(request.tipoBusqueda() != null ? request.tipoBusqueda() : TipoBusqueda.GENERAL)
                    .usuario(usuario)
                    .fechaInicio(inicio)
                    .fechaFin(LocalDateTime.now())
                    .duracionMs(duracion)
                    .totalResultados(resultados.size())
                    .fuentesConsultadas(resultadosPorFuente.size())
                    .fuentesConError(errores.size())
                    .resultadosJson(objectMapper.writeValueAsString(resultados.stream().limit(50).toList()))
                    .notas(request.notas())
                    .build();

            if (request.idInvestigacion() != null) {
                historial.setIdInvestigacion(Long.valueOf(request.idInvestigacion()));
            }

            historialRepository.save(historial);
            log.info("Historial guardado para búsqueda [{}]", idBusqueda);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar resultados: {}", e.getMessage());
        }
    }

    private int calcularProgreso(int procesadas, int total) {
        return total > 0 ? (procesadas * 100) / total : 0;
    }

    private EventoBusqueda crearEventoError(String idBusqueda, String mensaje) {
        return EventoBusqueda.builder()
                .idBusqueda(idBusqueda)
                .tipo(EventoBusqueda.TipoEvento.ERROR)
                .mensaje(mensaje)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenBusqueda obtenerBusqueda(String idBusqueda) {
        HistorialBusqueda historial = historialRepository.findByIdBusqueda(idBusqueda)
                .orElseThrow(() -> new BusquedaException("Búsqueda no encontrada: " + idBusqueda));

        return convertirHistorialAResumen(historial);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumenBusqueda> listarHistorial(String usuario, Pageable pageable) {
        return historialRepository.findByUsuario(usuario, pageable)
                .map(this::convertirHistorialAResumen);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumenBusqueda> buscarEnHistorial(String termino, Pageable pageable) {
        return historialRepository.buscarPorTermino(termino, pageable)
                .map(this::convertirHistorialAResumen);
    }

    private ResumenBusqueda convertirHistorialAResumen(HistorialBusqueda historial) {
        List<ResultadoBusqueda> resultados = Collections.emptyList();
        try {
            if (historial.getResultadosJson() != null) {
                resultados = objectMapper.readValue(historial.getResultadosJson(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ResultadoBusqueda.class));
            }
        } catch (JsonProcessingException e) {
            log.error("Error deserializando resultados: {}", e.getMessage());
        }

        return ResumenBusqueda.builder()
                .idBusqueda(historial.getIdBusqueda())
                .termino(historial.getTermino())
                .tipoBusqueda(historial.getTipoBusqueda())
                .usuario(historial.getUsuario())
                .fechaInicio(historial.getFechaInicio())
                .fechaFin(historial.getFechaFin())
                .duracionMs(historial.getDuracionMs())
                .totalResultados(historial.getTotalResultados())
                .resultados(resultados)
                .completado(true)
                .build();
    }

    @Override
    public List<Map<String, Object>> obtenerFuentesDisponibles() {
        return fuentes.stream()
                .map(f -> {
                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("tipo", f.getTipo());
                    info.put("nombre", f.getNombre());
                    info.put("descripcion", f.getDescripcion());
                    info.put("disponible", f.estaDisponible());
                    info.put("esExterna", f.esFuenteExterna());
                    info.put("prioridad", f.getPrioridad());
                    info.put("tiposBusqueda", f.getTiposBusquedaSoportados());
                    info.put("tiempoEstimadoMs", f.getTiempoEstimadoMs());
                    return info;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Set<TipoFuente> obtenerFuentesPorTipoBusqueda(TipoBusqueda tipoBusqueda) {
        return fuentes.stream()
                .filter(f -> f.estaDisponible() && f.getTiposBusquedaSoportados().contains(tipoBusqueda))
                .map(FuenteBusqueda::getTipo)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBusquedas", historialRepository.count());
        stats.put("totalResultados", historialRepository.totalResultadosGlobal());
        stats.put("promedioDuracionMs", historialRepository.promedioDuracion());
        stats.put("busquedasPorTipo", historialRepository.countByTipoBusqueda().stream()
                .collect(Collectors.toMap(
                        row -> ((TipoBusqueda) row[0]).name(),
                        row -> ((Number) row[1]).longValue()
                )));
        stats.put("fuentesDisponibles", fuentes.stream().filter(FuenteBusqueda::estaDisponible).count());
        stats.put("fuentesExternas", fuentes.stream().filter(f -> f.estaDisponible() && f.esFuenteExterna()).count());
        return stats;
    }

    @Override
    public void eliminarBusqueda(String idBusqueda) {
        HistorialBusqueda historial = historialRepository.findByIdBusqueda(idBusqueda)
                .orElseThrow(() -> new BusquedaException("Búsqueda no encontrada: " + idBusqueda));
        historialRepository.delete(historial);
        log.info("Búsqueda eliminada: {}", idBusqueda);
    }
}
