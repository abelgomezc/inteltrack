package com.inteltrack.geolocalizacion.service.impl;

import com.inteltrack.geolocalizacion.dto.*;
import com.inteltrack.geolocalizacion.entity.UbicacionRegistro;
import com.inteltrack.geolocalizacion.entity.ZonaInteres;
import com.inteltrack.geolocalizacion.repository.UbicacionRegistroRepository;
import com.inteltrack.geolocalizacion.repository.ZonaInteresRepository;
import com.inteltrack.geolocalizacion.service.GeolocalizacionService;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GeolocalizacionServiceImpl implements GeolocalizacionService {

    private final UbicacionRegistroRepository ubicacionRepository;
    private final ZonaInteresRepository zonaRepository;
    private final PersonaRepository personaRepository;

    // Coordenadas de ciudades de Ecuador para datos demo
    private static final Map<String, double[]> CIUDADES_EC = Map.of(
            "Guayaquil", new double[]{-2.1894, -79.8891},
            "Quito", new double[]{-0.1807, -78.4678},
            "Cuenca", new double[]{-2.9001, -79.0059},
            "Manta", new double[]{-0.9677, -80.7089},
            "Machala", new double[]{-3.2581, -79.9554}
    );

    @Override
    public UbicacionResponse registrarUbicacion(UbicacionRegistro ubicacion) {
        ubicacion = ubicacionRepository.save(ubicacion);
        log.info("Ubicación registrada: ID={}, Coords=({}, {})",
                ubicacion.getId(), ubicacion.getLatitud(), ubicacion.getLongitud());
        return UbicacionResponse.fromEntity(ubicacion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponse> obtenerUbicacionesPersona(Long idPersona) {
        return ubicacionRepository.findByIdPersonaOrderByFechaRegistroDesc(idPersona)
                .stream().map(UbicacionResponse::fromEntity).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponse> obtenerUbicacionesVehiculo(Long idVehiculo) {
        return ubicacionRepository.findByIdVehiculoOrderByFechaRegistroDesc(idVehiculo)
                .stream().map(UbicacionResponse::fromEntity).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponse> obtenerUbicacionesCaso(Long idCaso) {
        return ubicacionRepository.findByIdCasoOrderByFechaRegistroDesc(idCaso)
                .stream().map(UbicacionResponse::fromEntity).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponse> obtenerUbicacionesEnArea(Double latMin, Double latMax, Double lonMin, Double lonMax) {
        return ubicacionRepository.findEnArea(latMin, latMax, lonMin, lonMax)
                .stream().map(UbicacionResponse::fromEntity).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponse> obtenerUbicacionesCercanas(Double latitud, Double longitud, Double radioKm) {
        // Aproximación: 1 grado ≈ 111 km
        double delta = radioKm / 111.0;
        return ubicacionRepository.findCercaDePunto(latitud, longitud, delta, delta)
                .stream().map(UbicacionResponse::fromEntity).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeatmapPoint> generarHeatmapGeneral(LocalDateTime desde, LocalDateTime hasta) {
        List<UbicacionRegistro> ubicaciones = ubicacionRepository.findByRangoFechas(desde, hasta);
        return agruparEnHeatmap(ubicaciones);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeatmapPoint> generarHeatmapPorPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        List<UbicacionRegistro> ubicaciones = ubicacionRepository.findByPersonaYRangoFechas(idPersona, desde, hasta);
        return agruparEnHeatmap(ubicaciones);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeatmapPoint> generarHeatmapPorCaso(Long idCaso) {
        List<UbicacionRegistro> ubicaciones = ubicacionRepository.findByIdCasoOrderByFechaRegistroDesc(idCaso);
        return agruparEnHeatmap(ubicaciones);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HeatmapPoint> generarHeatmapZonasCalientes() {
        return zonaRepository.findZonasCalientes().stream()
                .map(z -> HeatmapPoint.builder()
                        .latitud(z.getLatitudCentro())
                        .longitud(z.getLongitudCentro())
                        .intensidad(z.getPuntuacionCalor() / 100.0)
                        .conteo(z.getTotalIncidentes())
                        .etiqueta(z.getNombre())
                        .build())
                .collect(Collectors.toList());
    }

    private List<HeatmapPoint> agruparEnHeatmap(List<UbicacionRegistro> ubicaciones) {
        // Agrupar por cuadrículas de ~100m
        Map<String, List<UbicacionRegistro>> grupos = new HashMap<>();
        for (UbicacionRegistro u : ubicaciones) {
            String key = String.format("%.3f,%.3f", u.getLatitud(), u.getLongitud());
            grupos.computeIfAbsent(key, k -> new ArrayList<>()).add(u);
        }

        int maxConteo = grupos.values().stream().mapToInt(List::size).max().orElse(1);

        return grupos.entrySet().stream()
                .map(e -> {
                    String[] coords = e.getKey().split(",");
                    List<UbicacionRegistro> grupo = e.getValue();
                    return HeatmapPoint.builder()
                            .latitud(Double.parseDouble(coords[0]))
                            .longitud(Double.parseDouble(coords[1]))
                            .intensidad((double) grupo.size() / maxConteo)
                            .conteo(grupo.size())
                            .etiqueta(grupo.get(0).getNombreLugar())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RutaMovimiento generarRutaPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        List<UbicacionRegistro> ubicaciones = ubicacionRepository.findByPersonaYRangoFechas(idPersona, desde, hasta);
        return construirRuta(idPersona, "persona", ubicaciones);
    }

    @Override
    @Transactional(readOnly = true)
    public RutaMovimiento generarRutaVehiculo(Long idVehiculo, LocalDateTime desde, LocalDateTime hasta) {
        List<UbicacionRegistro> ubicaciones = ubicacionRepository.findByIdVehiculoOrderByFechaRegistroDesc(idVehiculo)
                .stream()
                .filter(u -> !u.getFechaRegistro().isBefore(desde) && !u.getFechaRegistro().isAfter(hasta))
                .sorted(Comparator.comparing(UbicacionRegistro::getFechaRegistro))
                .collect(Collectors.toList());
        return construirRuta(idVehiculo, "vehiculo", ubicaciones);
    }

    private RutaMovimiento construirRuta(Long idEntidad, String tipo, List<UbicacionRegistro> ubicaciones) {
        if (ubicaciones.isEmpty()) {
            return RutaMovimiento.builder()
                    .idEntidad(idEntidad)
                    .tipoEntidad(tipo)
                    .puntos(Collections.emptyList())
                    .distanciaTotalKm(0.0)
                    .duracionMinutos(0L)
                    .build();
        }

        List<RutaMovimiento.PuntoRuta> puntos = new ArrayList<>();
        double distanciaTotal = 0;
        Set<String> ciudades = new HashSet<>();

        for (int i = 0; i < ubicaciones.size(); i++) {
            UbicacionRegistro u = ubicaciones.get(i);
            long tiempoDetenido = 0;

            if (i < ubicaciones.size() - 1) {
                UbicacionRegistro siguiente = ubicaciones.get(i + 1);
                distanciaTotal += calcularDistanciaKm(u.getLatitud(), u.getLongitud(),
                        siguiente.getLatitud(), siguiente.getLongitud());
            }

            if (u.getCiudad() != null) ciudades.add(u.getCiudad());

            puntos.add(RutaMovimiento.PuntoRuta.builder()
                    .latitud(u.getLatitud())
                    .longitud(u.getLongitud())
                    .timestamp(u.getFechaRegistro())
                    .nombreLugar(u.getNombreLugar())
                    .ordenSecuencia(i + 1)
                    .tiempoDetenidoMinutos(tiempoDetenido)
                    .build());
        }

        LocalDateTime inicio = ubicaciones.get(0).getFechaRegistro();
        LocalDateTime fin = ubicaciones.get(ubicaciones.size() - 1).getFechaRegistro();
        long duracionMin = ChronoUnit.MINUTES.between(inicio, fin);

        return RutaMovimiento.builder()
                .idEntidad(idEntidad)
                .tipoEntidad(tipo)
                .fechaInicio(inicio)
                .fechaFin(fin)
                .puntos(puntos)
                .distanciaTotalKm(Math.round(distanciaTotal * 100.0) / 100.0)
                .duracionMinutos(duracionMin)
                .velocidadPromedioKmh(duracionMin > 0 ? (distanciaTotal / duracionMin) * 60 : 0)
                .totalParadas(puntos.size())
                .ciudadesVisitadas(new ArrayList<>(ciudades))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RutaMovimiento> obtenerRutasFrecuentes(Long idPersona) {
        // Simplificado: retornar la ruta del último mes
        LocalDateTime hace30Dias = LocalDateTime.now().minusDays(30);
        return List.of(generarRutaPersona(idPersona, hace30Dias, LocalDateTime.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public AnalisisProximidad analizarProximidadPersonas(Long idPersona1, Long idPersona2,
                                                          LocalDateTime desde, LocalDateTime hasta) {
        List<UbicacionRegistro> ub1 = ubicacionRepository.findByPersonaYRangoFechas(idPersona1, desde, hasta);
        List<UbicacionRegistro> ub2 = ubicacionRepository.findByPersonaYRangoFechas(idPersona2, desde, hasta);

        List<AnalisisProximidad.Encuentro> encuentros = new ArrayList<>();
        double distanciaTotal = 0;

        // Detectar coincidencias espaciotemporales (dentro de 100m y 30 min)
        for (UbicacionRegistro u1 : ub1) {
            for (UbicacionRegistro u2 : ub2) {
                double distancia = calcularDistanciaKm(u1.getLatitud(), u1.getLongitud(),
                        u2.getLatitud(), u2.getLongitud()) * 1000; // metros

                long diffMinutos = Math.abs(ChronoUnit.MINUTES.between(u1.getFechaRegistro(), u2.getFechaRegistro()));

                if (distancia < 200 && diffMinutos < 60) { // 200m, 1 hora
                    encuentros.add(AnalisisProximidad.Encuentro.builder()
                            .fechaHora(u1.getFechaRegistro())
                            .latitud(u1.getLatitud())
                            .longitud(u1.getLongitud())
                            .nombreLugar(u1.getNombreLugar())
                            .distanciaMetros(distancia)
                            .duracionMinutos(diffMinutos)
                            .descripcion("Coincidencia detectada")
                            .build());
                    distanciaTotal += distancia;
                }
            }
        }

        String patron = encuentros.size() > 5 ? "PATRON_FRECUENTE" :
                encuentros.size() > 2 ? "ENCUENTROS_MULTIPLES" :
                        encuentros.size() > 0 ? "ENCUENTRO_AISLADO" : "SIN_COINCIDENCIAS";

        double sospecha = Math.min(encuentros.size() * 0.15, 1.0);

        return AnalisisProximidad.builder()
                .idEntidad1(idPersona1)
                .tipoEntidad1("persona")
                .idEntidad2(idPersona2)
                .tipoEntidad2("persona")
                .encuentros(encuentros)
                .totalEncuentros(encuentros.size())
                .distanciaPromedioMetros(encuentros.isEmpty() ? 0 : distanciaTotal / encuentros.size())
                .patronDetectado(patron)
                .nivelSospecha(sospecha)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnalisisProximidad> detectarEncuentrosSospechosos(Long idPersona, LocalDateTime desde, LocalDateTime hasta) {
        // Buscar todas las personas que coincidieron con esta
        List<AnalisisProximidad> resultados = new ArrayList<>();
        List<UbicacionRegistro> misUbicaciones = ubicacionRepository.findByPersonaYRangoFechas(idPersona, desde, hasta);

        for (UbicacionRegistro u : misUbicaciones) {
            // Buscar otras personas cerca
            List<UbicacionRegistro> cercanas = ubicacionRepository.findCercaDePunto(
                    u.getLatitud(), u.getLongitud(), 0.002, 0.002); // ~200m

            Set<Long> otrasPersonas = cercanas.stream()
                    .filter(ub -> ub.getIdPersona() != null && !ub.getIdPersona().equals(idPersona))
                    .map(UbicacionRegistro::getIdPersona)
                    .collect(Collectors.toSet());

            for (Long otraPersona : otrasPersonas) {
                AnalisisProximidad analisis = analizarProximidadPersonas(idPersona, otraPersona, desde, hasta);
                if (analisis.totalEncuentros() > 0) {
                    resultados.add(analisis);
                }
            }
        }

        return resultados.stream()
                .sorted((a, b) -> Double.compare(b.nivelSospecha(), a.nivelSospecha()))
                .distinct()
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnalisisProximidad> detectarCoincidenciasEnZona(Long idZona, LocalDateTime desde, LocalDateTime hasta) {
        ZonaInteres zona = zonaRepository.findById(idZona).orElse(null);
        if (zona == null) return Collections.emptyList();

        double delta = zona.getRadioMetros() != null ? zona.getRadioMetros() / 111000.0 : 0.01;
        List<UbicacionRegistro> enZona = ubicacionRepository.findCercaDePunto(
                zona.getLatitudCentro(), zona.getLongitudCentro(), delta, delta);

        // Agrupar por persona
        Map<Long, List<UbicacionRegistro>> porPersona = enZona.stream()
                .filter(u -> u.getIdPersona() != null)
                .collect(Collectors.groupingBy(UbicacionRegistro::getIdPersona));

        List<Long> personas = new ArrayList<>(porPersona.keySet());
        List<AnalisisProximidad> resultados = new ArrayList<>();

        for (int i = 0; i < personas.size(); i++) {
            for (int j = i + 1; j < personas.size(); j++) {
                AnalisisProximidad analisis = analizarProximidadPersonas(personas.get(i), personas.get(j), desde, hasta);
                if (analisis.totalEncuentros() > 0) {
                    resultados.add(analisis);
                }
            }
        }

        return resultados;
    }

    @Override
    public ZonaInteres crearZonaInteres(ZonaInteres zona) {
        return zonaRepository.save(zona);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZonaInteres> obtenerZonasCalientes() {
        return zonaRepository.findZonasCalientes();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZonaInteres> obtenerZonasPorCaso(Long idCaso) {
        return zonaRepository.findByIdCaso(idCaso);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ZonaInteres> listarZonasActivas(Pageable pageable) {
        return zonaRepository.findByActivaTrue(pageable);
    }

    @Override
    public void actualizarPuntuacionCalor(Long idZona) {
        ZonaInteres zona = zonaRepository.findById(idZona).orElse(null);
        if (zona == null) return;

        double delta = zona.getRadioMetros() != null ? zona.getRadioMetros() / 111000.0 : 0.01;
        List<UbicacionRegistro> enZona = ubicacionRepository.findCercaDePunto(
                zona.getLatitudCentro(), zona.getLongitudCentro(), delta, delta);

        zona.setTotalIncidentes(enZona.size());
        zona.setPuntuacionCalor(Math.min(enZona.size() * 2.0, 100.0));
        zonaRepository.save(zona);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticasGeo() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUbicaciones", ubicacionRepository.count());
        stats.put("totalZonas", zonaRepository.count());
        stats.put("zonasCalientes", zonaRepository.findZonasCalientes().size());
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> contarUbicacionesPorCiudad(Long idPersona) {
        return ubicacionRepository.contarPorCiudadPersona(idPersona).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).longValue()
                ));
    }

    @Override
    public void generarDatosDemostracion() {
        log.info("Generando datos de demostración de geolocalización...");

        Random rand = new Random(42);

        // Crear zonas de interés
        crearZonasDemostracion();

        // Generar ubicaciones para personas 1-10
        for (long personaId = 1; personaId <= 10; personaId++) {
            generarUbicacionesPersona(personaId, rand);
        }

        log.info("Datos de demostración generados exitosamente");
    }

    private void crearZonasDemostracion() {
        List<ZonaInteres> zonas = List.of(
                ZonaInteres.builder()
                        .nombre("Centro Histórico Guayaquil - Zona Caliente")
                        .tipoZona(ZonaInteres.TipoZona.ZONA_CALIENTE)
                        .latitudCentro(-2.1894)
                        .longitudCentro(-79.8831)
                        .radioMetros(500.0)
                        .nivelRiesgo(NivelRiesgo.ALTO)
                        .ciudad("Guayaquil")
                        .totalIncidentes(45)
                        .puntuacionCalor(85.0)
                        .build(),
                ZonaInteres.builder()
                        .nombre("Sector La Mariscal - Punto de Encuentro")
                        .tipoZona(ZonaInteres.TipoZona.PUNTO_ENCUENTRO)
                        .latitudCentro(-0.2050)
                        .longitudCentro(-78.4900)
                        .radioMetros(300.0)
                        .nivelRiesgo(NivelRiesgo.MEDIO)
                        .ciudad("Quito")
                        .totalIncidentes(23)
                        .puntuacionCalor(55.0)
                        .build(),
                ZonaInteres.builder()
                        .nombre("Puerto Marítimo - Zona de Transacciones")
                        .tipoZona(ZonaInteres.TipoZona.PUNTO_TRANSACCION)
                        .latitudCentro(-2.2700)
                        .longitudCentro(-79.9100)
                        .radioMetros(800.0)
                        .nivelRiesgo(NivelRiesgo.CRITICO)
                        .ciudad("Guayaquil")
                        .totalIncidentes(67)
                        .puntuacionCalor(95.0)
                        .build()
        );

        zonaRepository.saveAll(zonas);
    }

    private void generarUbicacionesPersona(Long personaId, Random rand) {
        String[] ciudades = {"Guayaquil", "Quito", "Cuenca"};
        String ciudadBase = ciudades[rand.nextInt(ciudades.length)];
        double[] coordsBase = CIUDADES_EC.get(ciudadBase);

        LocalDateTime ahora = LocalDateTime.now();

        // Generar 20-50 ubicaciones en los últimos 30 días
        int numUbicaciones = 20 + rand.nextInt(31);

        for (int i = 0; i < numUbicaciones; i++) {
            LocalDateTime fecha = ahora.minusDays(rand.nextInt(30)).minusHours(rand.nextInt(24));

            // Variación de coordenadas (radio de ~5km)
            double lat = coordsBase[0] + (rand.nextDouble() - 0.5) * 0.1;
            double lon = coordsBase[1] + (rand.nextDouble() - 0.5) * 0.1;

            UbicacionRegistro.TipoFuenteUbicacion[] fuentes = UbicacionRegistro.TipoFuenteUbicacion.values();

            UbicacionRegistro ubicacion = UbicacionRegistro.builder()
                    .latitud(lat)
                    .longitud(lon)
                    .fechaRegistro(fecha)
                    .tipoFuente(fuentes[rand.nextInt(fuentes.length)])
                    .idPersona(personaId)
                    .ciudad(ciudadBase)
                    .pais("Ecuador")
                    .nombreLugar(generarNombreLugar(rand))
                    .precisionMetros(10.0 + rand.nextDouble() * 100)
                    .nivelConfianza(UbicacionRegistro.NivelConfianza.values()[rand.nextInt(3)])
                    .build();

            ubicacionRepository.save(ubicacion);
        }
    }

    private String generarNombreLugar(Random rand) {
        String[] lugares = {
                "Centro Comercial Mall del Sol", "Parque Centenario", "Terminal Terrestre",
                "Aeropuerto José Joaquín de Olmedo", "Universidad de Guayaquil",
                "Hospital Luis Vernaza", "Mercado Central", "Malecón 2000",
                "Plaza de las Artes", "Barrio Las Peñas", "Estación de Metrovía"
        };
        return lugares[rand.nextInt(lugares.length)];
    }

    private double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371; // Radio de la Tierra en km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
