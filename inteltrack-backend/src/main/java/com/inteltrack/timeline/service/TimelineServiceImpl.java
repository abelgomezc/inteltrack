package com.inteltrack.timeline.service;

import com.inteltrack.config.exception.RecursoNoEncontradoException;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.timeline.dto.CorrelacionTemporal;
import com.inteltrack.timeline.dto.TimelineResponse;
import com.inteltrack.timeline.entity.EventoTimeline;
import com.inteltrack.timeline.repository.EventoTimelineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TimelineServiceImpl implements TimelineService {

    private final EventoTimelineRepository repository;

    // Datos para generación demo
    private static final String[] UBICACIONES_ECUADOR = {
            "Centro Histórico, Quito", "La Mariscal, Quito", "Cumbayá, Quito",
            "Malecón 2000, Guayaquil", "Urdesa, Guayaquil", "Samborondón",
            "El Ejido, Cuenca", "Centro, Ambato", "Centro, Loja",
            "Manta Centro", "Salinas", "Esmeraldas Centro"
    };

    private static final double[][] COORDENADAS_ECUADOR = {
            {-0.2201, -78.5123}, {-0.2028, -78.4912}, {-0.1918, -78.4383},
            {-2.1894, -79.8891}, {-2.1539, -79.8967}, {-2.1282, -79.8364},
            {-2.8974, -79.0045}, {-1.2490, -78.6283}, {-3.9931, -79.2042},
            {-0.9677, -80.7089}, {-2.2186, -80.9515}, {0.9681, -79.6536}
    };

    @Override
    public TimelineResponse crear(EventoTimeline evento) {
        evento.setFechaCreacion(LocalDateTime.now());
        return TimelineResponse.fromEntity(repository.save(evento));
    }

    @Override
    public TimelineResponse actualizar(Long id, EventoTimeline eventoActualizado) {
        EventoTimeline evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado: " + id));

        evento.setTipoEvento(eventoActualizado.getTipoEvento());
        evento.setTitulo(eventoActualizado.getTitulo());
        evento.setDescripcion(eventoActualizado.getDescripcion());
        evento.setFechaEvento(eventoActualizado.getFechaEvento());
        evento.setFechaFinEvento(eventoActualizado.getFechaFinEvento());
        evento.setImportancia(eventoActualizado.getImportancia());
        evento.setUbicacion(eventoActualizado.getUbicacion());
        evento.setLatitud(eventoActualizado.getLatitud());
        evento.setLongitud(eventoActualizado.getLongitud());
        evento.setEtiquetas(eventoActualizado.getEtiquetas());

        return TimelineResponse.fromEntity(repository.save(evento));
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("Evento no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public TimelineResponse obtenerPorId(Long id) {
        return repository.findById(id)
                .map(TimelineResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorCaso(Long idCaso) {
        return repository.findByIdCasoOrderByFechaEventoAsc(idCaso).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorPersona(Long idPersona) {
        return repository.findByIdPersonaOrderByFechaEventoAsc(idPersona).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorEmpresa(Long idEmpresa) {
        return repository.findByIdEmpresaOrderByFechaEventoAsc(idEmpresa).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorVehiculo(Long idVehiculo) {
        return repository.findByIdVehiculoOrderByFechaEventoAsc(idVehiculo).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorRangoFechas(LocalDateTime desde, LocalDateTime hasta) {
        return repository.findByRangoFechas(desde, hasta).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorPersonaYFechas(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        return repository.findByPersonaAndRangoFechas(idPersona, desde, hasta).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerPorCasoYFechas(Long idCaso, LocalDateTime desde, LocalDateTime hasta) {
        return repository.findByCasoAndRangoFechas(idCaso, desde, hasta).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimelineResponse> buscar(String termino, Pageable pageable) {
        return repository.buscarPorTermino(termino, pageable)
                .map(TimelineResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimelineResponse> obtenerPorTipoEvento(EventoTimeline.TipoEvento tipo, Pageable pageable) {
        return repository.findByTipoEvento(tipo, pageable)
                .map(TimelineResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerEventosConUbicacion(LocalDateTime desde, LocalDateTime hasta) {
        return repository.findEventosConUbicacion(desde, hasta).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> obtenerEventosCercanos(Double latitud, Double longitud, Double radioKm) {
        return repository.findEventosCercanos(latitud, longitud, radioKm).stream()
                .map(TimelineResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CorrelacionTemporal analizarCorrelacion(List<Long> idsPersonas, LocalDateTime desde, LocalDateTime hasta) {
        List<EventoTimeline> eventos = repository.findEventosCorrelacionados(idsPersonas, desde, hasta);
        return calcularCorrelacion(eventos);
    }

    @Override
    @Transactional(readOnly = true)
    public CorrelacionTemporal analizarCorrelacionCaso(Long idCaso, LocalDateTime desde, LocalDateTime hasta) {
        List<EventoTimeline> eventos = repository.findByCasoAndRangoFechas(idCaso, desde, hasta);
        return calcularCorrelacion(eventos);
    }

    private CorrelacionTemporal calcularCorrelacion(List<EventoTimeline> eventos) {
        List<CorrelacionTemporal.ParEventos> pares = new ArrayList<>();
        double sumaDistanciaHoras = 0;

        // Comparar eventos cercanos en tiempo
        for (int i = 0; i < eventos.size() - 1; i++) {
            EventoTimeline e1 = eventos.get(i);
            for (int j = i + 1; j < eventos.size(); j++) {
                EventoTimeline e2 = eventos.get(j);

                long diferenciaMinutos = ChronoUnit.MINUTES.between(e1.getFechaEvento(), e2.getFechaEvento());

                // Solo correlacionar eventos dentro de 24 horas
                if (diferenciaMinutos <= 1440) {
                    Double distanciaKm = calcularDistancia(e1, e2);
                    String tipoCorrelacion = determinarTipoCorrelacion(diferenciaMinutos, distanciaKm);

                    if (tipoCorrelacion != null) {
                        pares.add(CorrelacionTemporal.ParEventos.builder()
                                .evento1(TimelineResponse.fromEntity(e1))
                                .evento2(TimelineResponse.fromEntity(e2))
                                .diferenciaMinutos(diferenciaMinutos)
                                .distanciaKm(distanciaKm)
                                .tipoCorrelacion(tipoCorrelacion)
                                .build());
                        sumaDistanciaHoras += diferenciaMinutos / 60.0;
                    }
                }
            }
        }

        String patronDetectado = detectarPatron(pares);
        double nivelCorrelacion = calcularNivelCorrelacion(pares, eventos.size());

        return CorrelacionTemporal.builder()
                .eventosCorrelacionados(pares)
                .totalCorrelaciones(pares.size())
                .promedioDistanciaHoras(pares.isEmpty() ? 0.0 : sumaDistanciaHoras / pares.size())
                .patronDetectado(patronDetectado)
                .nivelCorrelacion(nivelCorrelacion)
                .build();
    }

    private Double calcularDistancia(EventoTimeline e1, EventoTimeline e2) {
        if (e1.getLatitud() == null || e1.getLongitud() == null ||
            e2.getLatitud() == null || e2.getLongitud() == null) {
            return null;
        }

        // Fórmula de Haversine
        double R = 6371; // Radio de la Tierra en km
        double dLat = Math.toRadians(e2.getLatitud() - e1.getLatitud());
        double dLon = Math.toRadians(e2.getLongitud() - e1.getLongitud());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(e1.getLatitud())) * Math.cos(Math.toRadians(e2.getLatitud())) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String determinarTipoCorrelacion(long diferenciaMinutos, Double distanciaKm) {
        if (diferenciaMinutos <= 30) {
            return "SIMULTANEO";
        } else if (diferenciaMinutos <= 120) {
            return "SECUENCIAL";
        } else if (distanciaKm != null && distanciaKm < 5) {
            return "CAUSAL";
        }
        return diferenciaMinutos <= 360 ? "SECUENCIAL" : null;
    }

    private String detectarPatron(List<CorrelacionTemporal.ParEventos> pares) {
        if (pares.isEmpty()) return "SIN_PATRON";

        long simultaneos = pares.stream().filter(p -> "SIMULTANEO".equals(p.tipoCorrelacion())).count();
        long secuenciales = pares.stream().filter(p -> "SECUENCIAL".equals(p.tipoCorrelacion())).count();
        long causales = pares.stream().filter(p -> "CAUSAL".equals(p.tipoCorrelacion())).count();

        if (simultaneos > secuenciales && simultaneos > causales) {
            return "ACTIVIDAD_CONJUNTA";
        } else if (secuenciales > simultaneos) {
            return "CADENA_EVENTOS";
        } else if (causales > 0) {
            return "RELACION_CAUSAL";
        }
        return "CORRELACION_TEMPORAL";
    }

    private double calcularNivelCorrelacion(List<CorrelacionTemporal.ParEventos> pares, int totalEventos) {
        if (totalEventos < 2) return 0.0;
        int maxPares = (totalEventos * (totalEventos - 1)) / 2;
        return Math.min(1.0, (double) pares.size() / maxPares * 2);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> obtenerEstadisticasPorTipo() {
        Map<String, Long> stats = new HashMap<>();
        repository.contarPorTipoEvento().forEach(row ->
            stats.put(((EventoTimeline.TipoEvento) row[0]).name(), (Long) row[1])
        );
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarEventosPersona(Long idPersona) {
        return repository.countByIdPersona(idPersona);
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarEventosCaso(Long idCaso) {
        return repository.countByIdCaso(idCaso);
    }

    @Override
    public TimelineResponse verificarEvento(Long id, String verificadoPor) {
        EventoTimeline evento = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado: " + id));

        evento.setVerificado(true);
        evento.setVerificadoPor(verificadoPor);

        return TimelineResponse.fromEntity(repository.save(evento));
    }

    @Override
    public void generarDatosDemo(int cantidadEventos) {
        log.info("Generando {} eventos de timeline demo...", cantidadEventos);
        Random random = new Random();
        LocalDateTime ahora = LocalDateTime.now();

        EventoTimeline.TipoEvento[] tipos = EventoTimeline.TipoEvento.values();
        NivelRiesgo[] importancias = NivelRiesgo.values();

        String[][] eventosPorTipo = {
            // DELITO
            {"Robo a mano armada en local comercial", "Hurto de vehículo reportado", "Asalto a transeúnte",
             "Robo de domicilio", "Hurto de celular"},
            // ARRESTO
            {"Detenido por orden judicial", "Captura en flagrancia", "Arresto preventivo",
             "Detención por allanamiento", "Captura por Interpol"},
            // AVISTAMIENTO
            {"Avistado en centro comercial", "Visto en terminal terrestre", "Identificado en aeropuerto",
             "Reportado en zona residencial", "Observado en restaurante"},
            // TRANSACCION_FINANCIERA
            {"Retiro ATM sospechoso", "Transferencia internacional", "Depósito en efectivo",
             "Compra con tarjeta clonada", "Movimiento inusual de fondos"},
            // COMUNICACION
            {"Llamada interceptada", "Mensaje de texto relevante", "Email sospechoso detectado",
             "Comunicación cifrada identificada", "Contacto con número desconocido"},
            // VIAJE
            {"Salida del país por Quito", "Ingreso por Huaquillas", "Vuelo a Guayaquil",
             "Viaje terrestre a Colombia", "Cruce fronterizo detectado"},
            // REUNION
            {"Reunión en hotel", "Encuentro en parque", "Cita en restaurante",
             "Reunión clandestina", "Encuentro con contacto"},
            // PROPIEDAD
            {"Compra de inmueble", "Venta de vehículo", "Adquisición de terreno",
             "Transferencia de bienes", "Registro de propiedad"},
            // EMPLEO
            {"Nuevo empleo registrado", "Cambio de trabajo", "Inicio de actividad comercial",
             "Apertura de negocio", "Contrato laboral"},
            // LEGAL
            {"Audiencia judicial", "Demanda civil presentada", "Sentencia dictada",
             "Apelación registrada", "Proceso legal iniciado"},
            // MEDICO
            {"Atención de emergencia", "Consulta médica registrada", "Hospitalización",
             "Tratamiento ambulatorio", "Examen médico legal"},
            // EDUCACION
            {"Matrícula universitaria", "Graduación registrada", "Curso de capacitación",
             "Certificación obtenida", "Inscripción académica"},
            // ASOCIACION_CRIMINAL
            {"Vínculo con organización detectado", "Reunión con líder de banda", "Participación en red",
             "Conexión con grupo criminal", "Asociación sospechosa"},
            // TESTIMONIO
            {"Declaración de testigo", "Testimonio bajo juramento", "Declaración voluntaria",
             "Versión de informante", "Relato de víctima"},
            // EVIDENCIA
            {"Evidencia física encontrada", "Prueba digital obtenida", "Documento incautado",
             "Material audiovisual", "Objeto de interés hallado"},
            // OTRO
            {"Evento relevante registrado", "Actividad de interés", "Incidente documentado",
             "Situación reportada", "Hecho significativo"}
        };

        List<EventoTimeline> eventos = new ArrayList<>();

        for (int i = 0; i < cantidadEventos; i++) {
            int tipoIndex = random.nextInt(tipos.length);
            EventoTimeline.TipoEvento tipo = tipos[tipoIndex];
            String[] titulos = eventosPorTipo[tipoIndex];
            String titulo = titulos[random.nextInt(titulos.length)];

            int ubicacionIndex = random.nextInt(UBICACIONES_ECUADOR.length);
            double[] coords = COORDENADAS_ECUADOR[ubicacionIndex];

            // Variación en coordenadas
            double lat = coords[0] + (random.nextDouble() - 0.5) * 0.02;
            double lon = coords[1] + (random.nextDouble() - 0.5) * 0.02;

            // Fecha aleatoria en los últimos 2 años
            LocalDateTime fechaEvento = ahora.minusDays(random.nextInt(730))
                    .minusHours(random.nextInt(24))
                    .minusMinutes(random.nextInt(60));

            EventoTimeline evento = EventoTimeline.builder()
                    .tipoEvento(tipo)
                    .titulo(titulo)
                    .descripcion(generarDescripcion(tipo, titulo, random))
                    .fechaEvento(fechaEvento)
                    .fechaFinEvento(random.nextBoolean() ? fechaEvento.plusHours(random.nextInt(5)) : null)
                    .idCaso(random.nextBoolean() ? (long) (random.nextInt(15) + 1) : null)
                    .idPersona((long) (random.nextInt(50) + 1))
                    .idEmpresa(random.nextInt(10) < 2 ? (long) (random.nextInt(20) + 1) : null)
                    .idVehiculo(random.nextInt(10) < 3 ? (long) (random.nextInt(30) + 1) : null)
                    .importancia(importancias[random.nextInt(importancias.length)])
                    .ubicacion(UBICACIONES_ECUADOR[ubicacionIndex])
                    .latitud(lat)
                    .longitud(lon)
                    .fuenteInformacion(generarFuente(random))
                    .verificado(random.nextInt(10) < 7)
                    .verificadoPor(random.nextInt(10) < 7 ? "Analista " + (random.nextInt(5) + 1) : null)
                    .etiquetas(generarEtiquetas(tipo, random))
                    .icono(obtenerIcono(tipo))
                    .color(obtenerColor(tipo))
                    .build();

            eventos.add(evento);
        }

        repository.saveAll(eventos);
        log.info("Se generaron {} eventos de timeline", eventos.size());
    }

    private String generarDescripcion(EventoTimeline.TipoEvento tipo, String titulo, Random random) {
        String[] templates = {
            "Se registra %s. Información verificada por fuentes de inteligencia.",
            "Evento documentado: %s. Pendiente de corroboración adicional.",
            "Incidente reportado: %s. Se adjuntan evidencias al expediente.",
            "%s según información de campo. Requiere seguimiento.",
            "Registro de actividad: %s. Clasificación de seguridad aplicada."
        };
        return String.format(templates[random.nextInt(templates.length)], titulo.toLowerCase());
    }

    private String generarFuente(Random random) {
        String[] fuentes = {
            "Vigilancia directa", "Informante confidencial", "CCTV público",
            "Interceptación legal", "Registro público", "Denuncia ciudadana",
            "Cooperación internacional", "Análisis de redes sociales",
            "Investigación de campo", "Documentación oficial"
        };
        return fuentes[random.nextInt(fuentes.length)];
    }

    private String generarEtiquetas(EventoTimeline.TipoEvento tipo, Random random) {
        List<String> etiquetas = new ArrayList<>();
        etiquetas.add(tipo.name().toLowerCase());

        String[] extras = {"urgente", "verificado", "seguimiento", "prioridad", "confidencial", "relevante"};
        int numExtras = random.nextInt(3);
        for (int i = 0; i < numExtras; i++) {
            etiquetas.add(extras[random.nextInt(extras.length)]);
        }

        return String.join(",", etiquetas);
    }

    private String obtenerIcono(EventoTimeline.TipoEvento tipo) {
        return switch (tipo) {
            case DELITO -> "alert-triangle";
            case ARRESTO -> "user-x";
            case AVISTAMIENTO -> "eye";
            case TRANSACCION -> "dollar-sign";
            case COMUNICACION -> "phone";
            case VIAJE -> "plane";
            case REUNION -> "users";
            case ALLANAMIENTO -> "home";
            case AUDIENCIA -> "scale";
            case SENTENCIA -> "gavel";
            case LIBERACION -> "unlock";
            case VINCULACION -> "link";
            case ACTIVIDAD_DIGITAL -> "monitor";
            case TESTIMONIO -> "message-circle";
            case EVIDENCIA -> "file";
            case OTRO -> "info";
        };
    }

    private String obtenerColor(EventoTimeline.TipoEvento tipo) {
        return switch (tipo) {
            case DELITO -> "#ef4444";
            case ARRESTO -> "#f97316";
            case AVISTAMIENTO -> "#eab308";
            case TRANSACCION -> "#22c55e";
            case COMUNICACION -> "#3b82f6";
            case VIAJE -> "#8b5cf6";
            case REUNION -> "#ec4899";
            case ALLANAMIENTO -> "#14b8a6";
            case AUDIENCIA, SENTENCIA -> "#6366f1";
            case LIBERACION -> "#10b981";
            case VINCULACION -> "#8b5cf6";
            case ACTIVIDAD_DIGITAL -> "#06b6d4";
            case TESTIMONIO -> "#a855f7";
            case EVIDENCIA -> "#84cc16";
            case OTRO -> "#94a3b8";
        };
    }
}
