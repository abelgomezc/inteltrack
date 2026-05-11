package com.inteltrack.comunicaciones.service;

import com.inteltrack.comunicaciones.dto.AnalisisCDR;
import com.inteltrack.comunicaciones.dto.GrafoContactos;
import com.inteltrack.comunicaciones.entity.RegistroLlamada;
import com.inteltrack.comunicaciones.repository.RegistroLlamadaRepository;
import com.inteltrack.config.exception.RecursoNoEncontradoException;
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
public class ComunicacionesServiceImpl implements ComunicacionesService {

    private final RegistroLlamadaRepository repository;

    // Prefijos de operadores Ecuador
    private static final String[] PREFIJOS_CLARO = {"099", "098"};
    private static final String[] PREFIJOS_MOVISTAR = {"097", "096"};
    private static final String[] PREFIJOS_CNT = {"095", "094"};

    private static final String[] OPERADORES = {"Claro", "Movistar", "CNT"};

    private static final String[] ANTENAS_QUITO = {
            "UIO-NORTE-001", "UIO-NORTE-002", "UIO-CENTRO-001", "UIO-SUR-001",
            "UIO-VALLES-001", "UIO-CUMBAYA-001", "UIO-TUMBACO-001"
    };

    private static final String[] ANTENAS_GUAYAQUIL = {
            "GYE-NORTE-001", "GYE-CENTRO-001", "GYE-SUR-001", "GYE-SAMBO-001",
            "GYE-URDESA-001", "GYE-DURÁN-001"
    };

    @Override
    public RegistroLlamada crear(RegistroLlamada registro) {
        return repository.save(registro);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistroLlamada obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Registro de llamada no encontrado: " + id));
    }

    @Override
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException("Registro de llamada no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistroLlamada> obtenerPorNumero(String numero, Pageable pageable) {
        return repository.findByNumero(numero, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerPorPersona(Long idPersona) {
        return repository.findByPersona(idPersona);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerPorNumeroYFechas(String numero, LocalDateTime desde, LocalDateTime hasta) {
        return repository.findByNumeroAndRangoFechas(numero, desde, hasta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerPorImei(String imei) {
        return repository.findByImei(imei);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerPorAntena(String antena) {
        return repository.findByAntena(antena);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerLlamadasSospechosas() {
        return repository.findByEsSospechosaTrueOrderByFechaLlamadaDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerLlamadasInternacionales() {
        return repository.findByEsInternacionalTrueOrderByFechaLlamadaDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroLlamada> obtenerLlamadasHorarioInusual(String numero) {
        return repository.findLlamadasHorarioInusual(numero);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalisisCDR analizarCDR(String numero, LocalDateTime desde, LocalDateTime hasta) {
        List<RegistroLlamada> registros = repository.findByNumeroAndRangoFechas(numero, desde, hasta);
        return construirAnalisisCDR(numero, null, null, registros, desde, hasta);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalisisCDR analizarCDRPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        List<RegistroLlamada> registros = repository.findByPersona(idPersona);
        // Filtrar por fechas
        registros = registros.stream()
                .filter(r -> !r.getFechaLlamada().isBefore(desde) && !r.getFechaLlamada().isAfter(hasta))
                .collect(Collectors.toList());

        String numero = registros.isEmpty() ? null : registros.get(0).getNumeroOrigen();
        return construirAnalisisCDR(numero, idPersona, null, registros, desde, hasta);
    }

    private AnalisisCDR construirAnalisisCDR(String numero, Long idPersona, String nombrePersona,
                                             List<RegistroLlamada> registros,
                                             LocalDateTime desde, LocalDateTime hasta) {
        // Estadísticas generales
        int totalLlamadas = (int) registros.stream()
                .filter(r -> r.getTipoLlamada().name().startsWith("VOZ"))
                .count();
        int totalSMS = (int) registros.stream()
                .filter(r -> r.getTipoLlamada().name().startsWith("SMS"))
                .count();

        long duracionTotal = registros.stream()
                .mapToLong(r -> r.getDuracionSegundos() != null ? r.getDuracionSegundos() : 0)
                .sum();

        double duracionPromedio = registros.isEmpty() ? 0 :
                duracionTotal / (double) registros.size();

        // Contactos frecuentes
        Map<String, List<RegistroLlamada>> porContacto = new HashMap<>();
        for (RegistroLlamada r : registros) {
            String contacto = r.getNumeroOrigen().equals(numero) ? r.getNumeroDestino() : r.getNumeroOrigen();
            porContacto.computeIfAbsent(contacto, k -> new ArrayList<>()).add(r);
        }

        List<AnalisisCDR.ContactoFrecuente> contactosFrecuentes = porContacto.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .limit(10)
                .map(entry -> {
                    List<RegistroLlamada> llamadas = entry.getValue();
                    int llamadasVoz = (int) llamadas.stream()
                            .filter(r -> r.getTipoLlamada().name().startsWith("VOZ")).count();
                    int sms = (int) llamadas.stream()
                            .filter(r -> r.getTipoLlamada().name().startsWith("SMS")).count();
                    long duracion = llamadas.stream()
                            .mapToLong(r -> r.getDuracionSegundos() != null ? r.getDuracionSegundos() : 0)
                            .sum();

                    LocalDateTime primera = llamadas.stream()
                            .map(RegistroLlamada::getFechaLlamada)
                            .min(LocalDateTime::compareTo).orElse(null);
                    LocalDateTime ultima = llamadas.stream()
                            .map(RegistroLlamada::getFechaLlamada)
                            .max(LocalDateTime::compareTo).orElse(null);

                    String tipoRelacion = llamadas.size() > 20 ? "FRECUENTE" :
                            llamadas.size() > 5 ? "MODERADO" : "OCASIONAL";

                    return AnalisisCDR.ContactoFrecuente.builder()
                            .numero(entry.getKey())
                            .idPersona(llamadas.get(0).getIdPersonaDestino())
                            .nombrePersona(null) // Se podría enriquecer con servicio de personas
                            .totalLlamadas(llamadasVoz)
                            .totalSMS(sms)
                            .duracionTotalSegundos(duracion)
                            .primeraLlamada(primera)
                            .ultimaLlamada(ultima)
                            .tipoRelacion(tipoRelacion)
                            .build();
                })
                .collect(Collectors.toList());

        // Llamadas por hora
        Map<Integer, Integer> llamadasPorHora = new HashMap<>();
        for (int i = 0; i < 24; i++) llamadasPorHora.put(i, 0);
        registros.forEach(r -> {
            int hora = r.getFechaLlamada().getHour();
            llamadasPorHora.merge(hora, 1, Integer::sum);
        });

        // Llamadas por día de semana
        Map<String, Integer> llamadasPorDia = new LinkedHashMap<>();
        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        for (String dia : dias) llamadasPorDia.put(dia, 0);
        registros.forEach(r -> {
            String dia = dias[r.getFechaLlamada().getDayOfWeek().getValue() - 1];
            llamadasPorDia.merge(dia, 1, Integer::sum);
        });

        // Anomalías
        List<AnalisisCDR.AnomaliaDetectada> anomalias = detectarAnomalias(numero, desde, hasta);

        // Conteos especiales
        int llamadasSospechosas = (int) registros.stream().filter(RegistroLlamada::getEsSospechosa).count();
        int llamadasInternacionales = (int) registros.stream().filter(RegistroLlamada::getEsInternacional).count();

        // Antenas frecuentes
        Map<String, Long> antenasCont = registros.stream()
                .filter(r -> r.getAntenaOrigen() != null)
                .collect(Collectors.groupingBy(RegistroLlamada::getAntenaOrigen, Collectors.counting()));
        List<String> antenasFrecuentes = antenasCont.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Red de contactos (nodos)
        List<AnalisisCDR.NodoRed> redContactos = contactosFrecuentes.stream()
                .map(c -> AnalisisCDR.NodoRed.builder()
                        .id("N" + c.numero().replaceAll("[^0-9]", ""))
                        .numero(c.numero())
                        .nombre(c.nombrePersona())
                        .idPersona(c.idPersona())
                        .totalInteracciones(c.totalLlamadas() + c.totalSMS())
                        .peso((double) (c.totalLlamadas() + c.totalSMS()) / registros.size())
                        .grupo(c.tipoRelacion())
                        .build())
                .collect(Collectors.toList());

        return AnalisisCDR.builder()
                .numeroAnalizado(numero)
                .idPersona(idPersona)
                .nombrePersona(nombrePersona)
                .periodoDesde(desde)
                .periodoHasta(hasta)
                .totalLlamadas(totalLlamadas)
                .totalSMS(totalSMS)
                .duracionTotalSegundos(duracionTotal)
                .duracionPromedioSegundos(duracionPromedio)
                .contactosFrecuentes(contactosFrecuentes)
                .llamadasPorHora(llamadasPorHora)
                .llamadasPorDiaSemana(llamadasPorDia)
                .anomalias(anomalias)
                .llamadasSospechosas(llamadasSospechosas)
                .llamadasInternacionales(llamadasInternacionales)
                .antenasMasFrecuentes(antenasFrecuentes)
                .redContactos(redContactos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public GrafoContactos generarGrafoContactos(String numero, LocalDateTime desde, LocalDateTime hasta, int profundidad) {
        Set<String> nodosVisitados = new HashSet<>();
        List<GrafoContactos.Nodo> nodos = new ArrayList<>();
        List<GrafoContactos.Enlace> enlaces = new ArrayList<>();

        // BFS para construir el grafo
        Queue<String> cola = new LinkedList<>();
        Map<String, Integer> nivel = new HashMap<>();

        cola.add(numero);
        nivel.put(numero, 0);
        nodosVisitados.add(numero);

        while (!cola.isEmpty()) {
            String actual = cola.poll();
            int nivelActual = nivel.get(actual);

            if (nivelActual > profundidad) continue;

            // Agregar nodo
            List<RegistroLlamada> registros = repository.findByNumeroAndRangoFechas(actual, desde, hasta);
            int totalInteracciones = registros.size();

            nodos.add(GrafoContactos.Nodo.builder()
                    .id("N" + actual.replaceAll("[^0-9]", ""))
                    .label(ofuscarNumero(actual))
                    .tipo("telefono")
                    .idEntidad(null)
                    .size(Math.min(50, 10 + totalInteracciones))
                    .color(nivelActual == 0 ? "#ef4444" : nivelActual == 1 ? "#f97316" : "#3b82f6")
                    .grupo("Nivel " + nivelActual)
                    .x(null)
                    .y(null)
                    .datos(Map.of("numero", actual, "nivel", nivelActual))
                    .build());

            // Encontrar contactos
            if (nivelActual < profundidad) {
                Map<String, Integer> contactos = new HashMap<>();
                for (RegistroLlamada r : registros) {
                    String contacto = r.getNumeroOrigen().equals(actual) ? r.getNumeroDestino() : r.getNumeroOrigen();
                    contactos.merge(contacto, 1, Integer::sum);
                }

                for (Map.Entry<String, Integer> entry : contactos.entrySet()) {
                    String contacto = entry.getKey();
                    int peso = entry.getValue();

                    // Agregar enlace
                    enlaces.add(GrafoContactos.Enlace.builder()
                            .id("E" + actual.replaceAll("[^0-9]", "") + "-" + contacto.replaceAll("[^0-9]", ""))
                            .source("N" + actual.replaceAll("[^0-9]", ""))
                            .target("N" + contacto.replaceAll("[^0-9]", ""))
                            .tipo("llamada")
                            .weight(peso)
                            .color(peso > 10 ? "#ef4444" : peso > 5 ? "#f97316" : "#94a3b8")
                            .bidireccional(true)
                            .build());

                    if (!nodosVisitados.contains(contacto)) {
                        nodosVisitados.add(contacto);
                        cola.add(contacto);
                        nivel.put(contacto, nivelActual + 1);
                    }
                }
            }
        }

        // Calcular métricas
        double densidad = nodos.size() > 1 ?
                (2.0 * enlaces.size()) / (nodos.size() * (nodos.size() - 1)) : 0;

        String nodoCentral = nodos.stream()
                .max(Comparator.comparingInt(n -> n.size()))
                .map(GrafoContactos.Nodo::label)
                .orElse(null);

        return GrafoContactos.builder()
                .nodos(nodos)
                .enlaces(enlaces)
                .metricas(GrafoContactos.MetricasGrafo.builder()
                        .totalNodos(nodos.size())
                        .totalEnlaces(enlaces.size())
                        .densidad(densidad)
                        .nodoCentral(nodoCentral)
                        .numClusters(calcularClusters(nodos.size()))
                        .nodosPuente(List.of())
                        .build())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public GrafoContactos generarGrafoPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        List<RegistroLlamada> registros = repository.findByPersona(idPersona);
        if (registros.isEmpty()) {
            return GrafoContactos.builder()
                    .nodos(List.of())
                    .enlaces(List.of())
                    .metricas(GrafoContactos.MetricasGrafo.builder()
                            .totalNodos(0).totalEnlaces(0).densidad(0.0)
                            .nodoCentral(null).numClusters(0).nodosPuente(List.of())
                            .build())
                    .build();
        }

        String numero = registros.get(0).getNumeroOrigen();
        return generarGrafoContactos(numero, desde, hasta, 2);
    }

    private String ofuscarNumero(String numero) {
        if (numero == null || numero.length() < 7) return numero;
        return numero.substring(0, 3) + "****" + numero.substring(numero.length() - 3);
    }

    private int calcularClusters(int numNodos) {
        if (numNodos < 5) return 1;
        if (numNodos < 15) return 2;
        if (numNodos < 30) return 3;
        return 4;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnalisisCDR.AnomaliaDetectada> detectarAnomalias(String numero, LocalDateTime desde, LocalDateTime hasta) {
        List<AnalisisCDR.AnomaliaDetectada> anomalias = new ArrayList<>();
        List<RegistroLlamada> registros = repository.findByNumeroAndRangoFechas(numero, desde, hasta);

        // 1. Horario inusual (madrugada)
        List<RegistroLlamada> madrugada = registros.stream()
                .filter(r -> {
                    int hora = r.getFechaLlamada().getHour();
                    return hora >= 0 && hora <= 5;
                })
                .collect(Collectors.toList());

        if (!madrugada.isEmpty()) {
            anomalias.add(AnalisisCDR.AnomaliaDetectada.builder()
                    .tipo("HORARIO_INUSUAL")
                    .descripcion(madrugada.size() + " llamadas en horario de madrugada (00:00-05:00)")
                    .fechaDeteccion(LocalDateTime.now())
                    .severidad(Math.min(1.0, madrugada.size() * 0.1))
                    .build());
        }

        // 2. Duración extrema
        List<RegistroLlamada> duracionExtrema = registros.stream()
                .filter(r -> r.getDuracionSegundos() != null && r.getDuracionSegundos() > 3600)
                .collect(Collectors.toList());

        if (!duracionExtrema.isEmpty()) {
            anomalias.add(AnalisisCDR.AnomaliaDetectada.builder()
                    .tipo("DURACION_EXTREMA")
                    .descripcion(duracionExtrema.size() + " llamadas de más de 1 hora de duración")
                    .fechaDeteccion(LocalDateTime.now())
                    .severidad(Math.min(1.0, duracionExtrema.size() * 0.15))
                    .build());
        }

        // 3. Patrón ráfaga (muchas llamadas en poco tiempo)
        registros.sort(Comparator.comparing(RegistroLlamada::getFechaLlamada));
        for (int i = 0; i < registros.size() - 5; i++) {
            long minutos = ChronoUnit.MINUTES.between(
                    registros.get(i).getFechaLlamada(),
                    registros.get(i + 5).getFechaLlamada()
            );
            if (minutos <= 10) {
                anomalias.add(AnalisisCDR.AnomaliaDetectada.builder()
                        .tipo("PATRON_RAFAGA")
                        .descripcion("6+ llamadas en menos de 10 minutos detectadas el " +
                                registros.get(i).getFechaLlamada().toLocalDate())
                        .fechaDeteccion(LocalDateTime.now())
                        .severidad(0.7)
                        .build());
                break;
            }
        }

        // 4. Llamadas internacionales frecuentes
        long internacionales = registros.stream().filter(RegistroLlamada::getEsInternacional).count();
        if (internacionales > 5) {
            anomalias.add(AnalisisCDR.AnomaliaDetectada.builder()
                    .tipo("COMUNICACION_INTERNACIONAL")
                    .descripcion(internacionales + " llamadas internacionales en el período")
                    .fechaDeteccion(LocalDateTime.now())
                    .severidad(Math.min(1.0, internacionales * 0.08))
                    .build());
        }

        // 5. Nuevo contacto con alta frecuencia
        Map<String, List<RegistroLlamada>> porContacto = new HashMap<>();
        for (RegistroLlamada r : registros) {
            String contacto = r.getNumeroOrigen().equals(numero) ? r.getNumeroDestino() : r.getNumeroOrigen();
            porContacto.computeIfAbsent(contacto, k -> new ArrayList<>()).add(r);
        }

        for (Map.Entry<String, List<RegistroLlamada>> entry : porContacto.entrySet()) {
            List<RegistroLlamada> llamadas = entry.getValue();
            if (llamadas.size() >= 10) {
                LocalDateTime primera = llamadas.stream()
                        .map(RegistroLlamada::getFechaLlamada)
                        .min(LocalDateTime::compareTo).orElse(null);
                LocalDateTime ultima = llamadas.stream()
                        .map(RegistroLlamada::getFechaLlamada)
                        .max(LocalDateTime::compareTo).orElse(null);

                if (primera != null && ultima != null) {
                    long diasContacto = ChronoUnit.DAYS.between(primera, ultima);
                    if (diasContacto <= 7 && llamadas.size() >= 15) {
                        anomalias.add(AnalisisCDR.AnomaliaDetectada.builder()
                                .tipo("CONTACTO_INTENSIVO")
                                .descripcion("Alta frecuencia de comunicación con " +
                                        ofuscarNumero(entry.getKey()) + " (" + llamadas.size() + " llamadas en " + diasContacto + " días)")
                                .fechaDeteccion(LocalDateTime.now())
                                .severidad(0.6)
                                .build());
                    }
                }
            }
        }

        return anomalias;
    }

    @Override
    public void generarDatosDemo(int cantidadRegistros) {
        log.info("Generando {} registros de llamadas demo...", cantidadRegistros);
        Random random = new Random();
        LocalDateTime ahora = LocalDateTime.now();

        // Generar números de teléfono ficticios
        List<String> numeros = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            String prefijo = switch (random.nextInt(3)) {
                case 0 -> PREFIJOS_CLARO[random.nextInt(PREFIJOS_CLARO.length)];
                case 1 -> PREFIJOS_MOVISTAR[random.nextInt(PREFIJOS_MOVISTAR.length)];
                default -> PREFIJOS_CNT[random.nextInt(PREFIJOS_CNT.length)];
            };
            numeros.add(prefijo + String.format("%07d", random.nextInt(10000000)));
        }

        // Generar IMEIs ficticios
        List<String> imeis = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            imeis.add(String.format("%015d", Math.abs(random.nextLong() % 1000000000000000L)));
        }

        RegistroLlamada.TipoLlamada[] tipos = RegistroLlamada.TipoLlamada.values();
        RegistroLlamada.EstadoLlamada[] estados = RegistroLlamada.EstadoLlamada.values();

        List<RegistroLlamada> registros = new ArrayList<>();

        for (int i = 0; i < cantidadRegistros; i++) {
            String numeroOrigen = numeros.get(random.nextInt(numeros.size()));
            String numeroDestino;
            do {
                numeroDestino = numeros.get(random.nextInt(numeros.size()));
            } while (numeroDestino.equals(numeroOrigen));

            RegistroLlamada.TipoLlamada tipo = tipos[random.nextInt(tipos.length)];
            boolean esSMS = tipo.name().contains("SMS");

            // Fecha aleatoria en los últimos 6 meses
            LocalDateTime fecha = ahora.minusDays(random.nextInt(180))
                    .minusHours(random.nextInt(24))
                    .minusMinutes(random.nextInt(60));

            // Duración según tipo
            int duracion = esSMS ? 0 :
                    tipo == RegistroLlamada.TipoLlamada.DATOS ? random.nextInt(3600) :
                    random.nextInt(1800); // Max 30 min para llamadas normales

            // Seleccionar antenas
            String[] antenas = random.nextBoolean() ? ANTENAS_QUITO : ANTENAS_GUAYAQUIL;
            String antenaOrigen = antenas[random.nextInt(antenas.length)];
            String antenaDestino = antenas[random.nextInt(antenas.length)];

            // Coordenadas aproximadas según antena
            double latOrigen = antenaOrigen.startsWith("UIO") ? -0.18 + random.nextDouble() * 0.1 : -2.15 + random.nextDouble() * 0.1;
            double lonOrigen = antenaOrigen.startsWith("UIO") ? -78.5 + random.nextDouble() * 0.1 : -79.9 + random.nextDouble() * 0.1;

            boolean esInternacional = random.nextInt(100) < 3; // 3% internacionales
            boolean esSospechosa = random.nextInt(100) < 5; // 5% sospechosas

            RegistroLlamada registro = RegistroLlamada.builder()
                    .numeroOrigen(numeroOrigen)
                    .numeroDestino(esInternacional ? "+1" + String.format("%010d", random.nextInt(Integer.MAX_VALUE)) : numeroDestino)
                    .fechaLlamada(fecha)
                    .duracionSegundos(duracion)
                    .tipoLlamada(tipo)
                    .estadoLlamada(estados[random.nextInt(estados.length)])
                    .idPersonaOrigen((long) (random.nextInt(50) + 1))
                    .idPersonaDestino(esInternacional ? null : (long) (random.nextInt(50) + 1))
                    .imeiOrigen(imeis.get(random.nextInt(imeis.size())))
                    .imeiDestino(esInternacional ? null : imeis.get(random.nextInt(imeis.size())))
                    .antenaOrigen(antenaOrigen)
                    .antenDestino(antenaDestino)
                    .latitudOrigen(latOrigen)
                    .longitudOrigen(lonOrigen)
                    .latitudDestino(esInternacional ? null : latOrigen + (random.nextDouble() - 0.5) * 0.1)
                    .longitudDestino(esInternacional ? null : lonOrigen + (random.nextDouble() - 0.5) * 0.1)
                    .operadorOrigen(OPERADORES[random.nextInt(OPERADORES.length)])
                    .operadorDestino(OPERADORES[random.nextInt(OPERADORES.length)])
                    .esInternacional(esInternacional)
                    .esSospechosa(esSospechosa)
                    .notas(esSospechosa ? "Llamada marcada para revisión" : null)
                    .build();

            registros.add(registro);
        }

        repository.saveAll(registros);
        log.info("Se generaron {} registros de llamadas CDR", registros.size());
    }
}
