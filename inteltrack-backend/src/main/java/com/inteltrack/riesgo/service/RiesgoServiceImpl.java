package com.inteltrack.riesgo.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inteltrack.config.exception.RecursoNoEncontradoException;
import com.inteltrack.riesgo.dto.AlertaRiesgoResponse;
import com.inteltrack.riesgo.dto.AnalisisRiesgoResponse;
import com.inteltrack.riesgo.dto.PerfilRiesgoResponse;
import com.inteltrack.riesgo.entity.AlertaRiesgo;
import com.inteltrack.riesgo.entity.HistorialRiesgo;
import com.inteltrack.riesgo.entity.PerfilRiesgo;
import com.inteltrack.riesgo.repository.AlertaRiesgoRepository;
import com.inteltrack.riesgo.repository.HistorialRiesgoRepository;
import com.inteltrack.riesgo.repository.PerfilRiesgoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RiesgoServiceImpl implements RiesgoService {

    private final PerfilRiesgoRepository perfilRepository;
    private final HistorialRiesgoRepository historialRepository;
    private final AlertaRiesgoRepository alertaRepository;
    private final ObjectMapper objectMapper;

    // Pesos de factores de riesgo (simulación de modelo ML)
    private static final Map<String, Double> PESOS_FACTORES = Map.of(
            "ANTECEDENTES_PENALES", 0.25,
            "ASOCIACIONES_CRIMINALES", 0.20,
            "ESTABILIDAD_LABORAL", 0.10,
            "ESTABILIDAD_RESIDENCIAL", 0.10,
            "HISTORIAL_COMUNICACIONES", 0.15,
            "PATRON_MOVIMIENTO", 0.10,
            "PERFIL_FINANCIERO", 0.10
    );

    @Override
    @Transactional(readOnly = true)
    public PerfilRiesgoResponse obtenerPerfilPorPersona(Long idPersona) {
        PerfilRiesgo perfil = perfilRepository.findByIdPersona(idPersona)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil de riesgo no encontrado para persona: " + idPersona));
        return convertirAResponse(perfil);
    }

    @Override
    public PerfilRiesgoResponse calcularRiesgo(Long idPersona) {
        // Verificar si ya existe
        Optional<PerfilRiesgo> existente = perfilRepository.findByIdPersona(idPersona);
        if (existente.isPresent()) {
            return recalcularRiesgo(idPersona);
        }

        // Calcular nuevo perfil
        Map<String, Double> factores = calcularFactores(idPersona);
        double puntuacion = calcularPuntuacionTotal(factores);
        PerfilRiesgo.NivelRiesgo nivel = determinarNivel(puntuacion);

        PerfilRiesgo perfil = PerfilRiesgo.builder()
                .idPersona(idPersona)
                .puntuacionRiesgo(puntuacion)
                .nivelRiesgo(nivel)
                .probabilidadReincidencia(calcularProbabilidadReincidencia(puntuacion))
                .factoresRiesgo(serializarFactores(factores))
                .factoresProtectores(serializarFactoresProtectores(idPersona))
                .tendencia(PerfilRiesgo.Tendencia.INDETERMINADO)
                .ultimoCalculo(LocalDateTime.now())
                .build();

        perfil = perfilRepository.save(perfil);

        // Generar alertas si es necesario
        generarAlertasSiNecesario(perfil);

        return convertirAResponse(perfil);
    }

    @Override
    public PerfilRiesgoResponse recalcularRiesgo(Long idPersona) {
        PerfilRiesgo perfil = perfilRepository.findByIdPersona(idPersona)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil de riesgo no encontrado"));

        Double puntuacionAnterior = perfil.getPuntuacionRiesgo();

        // Recalcular
        Map<String, Double> factores = calcularFactores(idPersona);
        double nuevaPuntuacion = calcularPuntuacionTotal(factores);
        PerfilRiesgo.NivelRiesgo nuevoNivel = determinarNivel(nuevaPuntuacion);

        // Determinar tendencia
        PerfilRiesgo.Tendencia tendencia = determinarTendencia(puntuacionAnterior, nuevaPuntuacion);

        perfil.setPuntuacionRiesgo(nuevaPuntuacion);
        perfil.setNivelRiesgo(nuevoNivel);
        perfil.setProbabilidadReincidencia(calcularProbabilidadReincidencia(nuevaPuntuacion));
        perfil.setFactoresRiesgo(serializarFactores(factores));
        perfil.setTendencia(tendencia);
        perfil.setUltimoCalculo(LocalDateTime.now());

        perfil = perfilRepository.save(perfil);

        // Guardar historial
        historialRepository.save(HistorialRiesgo.builder()
                .idPerfilRiesgo(perfil.getId())
                .puntuacionAnterior(puntuacionAnterior)
                .puntuacionNueva(nuevaPuntuacion)
                .motivoCambio("Recálculo programado")
                .build());

        // Generar alertas si hubo cambio significativo
        if (Math.abs(nuevaPuntuacion - puntuacionAnterior) > 10) {
            generarAlertaCambioSignificativo(perfil, puntuacionAnterior, nuevaPuntuacion);
        }

        return convertirAResponse(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public AnalisisRiesgoResponse obtenerAnalisisCompleto(Long idPersona) {
        PerfilRiesgo perfil = perfilRepository.findByIdPersona(idPersona)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil de riesgo no encontrado"));

        PerfilRiesgoResponse perfilResponse = convertirAResponse(perfil);

        // Componentes de riesgo
        List<AnalisisRiesgoResponse.ComponenteRiesgo> componentes = construirComponentes(perfil);

        // Gráfico radar
        AnalisisRiesgoResponse.GraficoRadar radar = construirGraficoRadar(perfil);

        // Tendencia histórica
        AnalisisRiesgoResponse.TendenciaHistorica tendencia = construirTendenciaHistorica(perfil.getId());

        // Alertas recientes
        List<AlertaRiesgoResponse> alertas = alertaRepository
                .findByIdPersonaOrderByFechaGeneracionDesc(idPersona).stream()
                .limit(5)
                .map(AlertaRiesgoResponse::fromEntity)
                .collect(Collectors.toList());

        // Recomendaciones
        AnalisisRiesgoResponse.RecomendacionesAccion recomendaciones = generarRecomendaciones(perfil);

        // Métricas comparativas
        AnalisisRiesgoResponse.MetricasComparativas metricas = calcularMetricasComparativas(perfil);

        return AnalisisRiesgoResponse.builder()
                .perfil(perfilResponse)
                .componentesRiesgo(componentes)
                .graficoRadar(radar)
                .tendenciaHistorica(tendencia)
                .alertasRecientes(alertas)
                .recomendaciones(recomendaciones)
                .metricas(metricas)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilRiesgoResponse> obtenerPerfilesAltoRiesgo(Pageable pageable) {
        return perfilRepository.findByNivelRiesgo(PerfilRiesgo.NivelRiesgo.ALTO, pageable)
                .map(this::convertirAResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilRiesgoResponse> obtenerPorNivelRiesgo(PerfilRiesgo.NivelRiesgo nivel) {
        return perfilRepository.findByNivelRiesgoOrderByPuntuacionRiesgoDesc(nivel).stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilRiesgoResponse> obtenerEmpeorando() {
        return perfilRepository.findByTendencia(PerfilRiesgo.Tendencia.EMPEORANDO).stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilRiesgoResponse> obtenerTodos(Pageable pageable) {
        return perfilRepository.findAllOrdenadoPorRiesgo(pageable)
                .map(this::convertirAResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertaRiesgoResponse> obtenerAlertasPersona(Long idPersona) {
        return alertaRepository.findByIdPersonaOrderByFechaGeneracionDesc(idPersona).stream()
                .map(AlertaRiesgoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertaRiesgoResponse> obtenerAlertasActivas() {
        return alertaRepository.findByActivaTrueOrderByFechaGeneracionDesc().stream()
                .map(AlertaRiesgoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AlertaRiesgoResponse> obtenerAlertasActivas(Pageable pageable) {
        return alertaRepository.findByActivaTrue(pageable)
                .map(AlertaRiesgoResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertaRiesgoResponse> obtenerAlertasCriticas() {
        return alertaRepository.findBySeveridadesActivas(
                List.of(AlertaRiesgo.Severidad.CRITICA, AlertaRiesgo.Severidad.ALTA)
        ).stream()
                .map(AlertaRiesgoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public AlertaRiesgoResponse atenderAlerta(Long idAlerta, String atendidaPor) {
        AlertaRiesgo alerta = alertaRepository.findById(idAlerta)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta no encontrada: " + idAlerta));

        alerta.setActiva(false);
        alerta.setFechaAtendida(LocalDateTime.now());
        alerta.setAtendidaPor(atendidaPor);

        return AlertaRiesgoResponse.fromEntity(alertaRepository.save(alerta));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticasGenerales() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("promedioGeneral", perfilRepository.calcularPromedioGeneral());
        stats.put("totalPerfiles", perfilRepository.contarTotal());
        stats.put("distribucionNiveles", contarPorNivelRiesgo());
        stats.put("alertasActivasPorSeveridad", contarAlertasPorSeveridad());
        stats.put("alertasActivasPorTipo", contarAlertasPorTipo());

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> contarPorNivelRiesgo() {
        Map<String, Long> resultado = new HashMap<>();
        perfilRepository.contarPorNivelRiesgo().forEach(row ->
            resultado.put(((PerfilRiesgo.NivelRiesgo) row[0]).name(), (Long) row[1])
        );
        return resultado;
    }

    private Map<String, Long> contarAlertasPorSeveridad() {
        Map<String, Long> resultado = new HashMap<>();
        alertaRepository.contarActivasPorSeveridad().forEach(row ->
            resultado.put(((AlertaRiesgo.Severidad) row[0]).name(), (Long) row[1])
        );
        return resultado;
    }

    private Map<String, Long> contarAlertasPorTipo() {
        Map<String, Long> resultado = new HashMap<>();
        alertaRepository.contarActivasPorTipo().forEach(row ->
            resultado.put(((AlertaRiesgo.TipoAlerta) row[0]).name(), (Long) row[1])
        );
        return resultado;
    }

    // ============ Métodos de cálculo (simulación ML) ============

    private Map<String, Double> calcularFactores(Long idPersona) {
        Random random = new Random(idPersona); // Determinístico por persona
        Map<String, Double> factores = new HashMap<>();

        // Simular factores basados en ID de persona (para demo)
        factores.put("ANTECEDENTES_PENALES", Math.min(100, random.nextDouble() * 80 + idPersona % 20));
        factores.put("ASOCIACIONES_CRIMINALES", Math.min(100, random.nextDouble() * 60 + (idPersona % 30)));
        factores.put("ESTABILIDAD_LABORAL", 100 - random.nextDouble() * 50);
        factores.put("ESTABILIDAD_RESIDENCIAL", 100 - random.nextDouble() * 40);
        factores.put("HISTORIAL_COMUNICACIONES", random.nextDouble() * 70);
        factores.put("PATRON_MOVIMIENTO", random.nextDouble() * 60);
        factores.put("PERFIL_FINANCIERO", random.nextDouble() * 50);

        return factores;
    }

    private double calcularPuntuacionTotal(Map<String, Double> factores) {
        double total = 0;
        for (Map.Entry<String, Double> entry : factores.entrySet()) {
            Double peso = PESOS_FACTORES.getOrDefault(entry.getKey(), 0.1);
            total += entry.getValue() * peso;
        }
        return Math.min(100, Math.max(0, total));
    }

    private PerfilRiesgo.NivelRiesgo determinarNivel(double puntuacion) {
        if (puntuacion < 15) return PerfilRiesgo.NivelRiesgo.MUY_BAJO;
        if (puntuacion < 30) return PerfilRiesgo.NivelRiesgo.BAJO;
        if (puntuacion < 50) return PerfilRiesgo.NivelRiesgo.MEDIO;
        if (puntuacion < 70) return PerfilRiesgo.NivelRiesgo.ALTO;
        if (puntuacion < 85) return PerfilRiesgo.NivelRiesgo.MUY_ALTO;
        return PerfilRiesgo.NivelRiesgo.CRITICO;
    }

    private double calcularProbabilidadReincidencia(double puntuacion) {
        // Función sigmoidea para probabilidad
        return 1.0 / (1.0 + Math.exp(-0.1 * (puntuacion - 50)));
    }

    private PerfilRiesgo.Tendencia determinarTendencia(Double anterior, Double nueva) {
        if (anterior == null) return PerfilRiesgo.Tendencia.INDETERMINADO;
        double diferencia = nueva - anterior;
        if (diferencia > 5) return PerfilRiesgo.Tendencia.EMPEORANDO;
        if (diferencia < -5) return PerfilRiesgo.Tendencia.MEJORANDO;
        return PerfilRiesgo.Tendencia.ESTABLE;
    }

    private String serializarFactores(Map<String, Double> factores) {
        try {
            return objectMapper.writeValueAsString(factores);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String serializarFactoresProtectores(Long idPersona) {
        Random random = new Random(idPersona);
        List<Map<String, Object>> protectores = new ArrayList<>();

        if (random.nextBoolean()) {
            protectores.add(Map.of("codigo", "EMPLEO_ESTABLE", "nombre", "Empleo estable", "impacto", -5.0));
        }
        if (random.nextBoolean()) {
            protectores.add(Map.of("codigo", "RED_FAMILIAR", "nombre", "Red familiar de apoyo", "impacto", -3.0));
        }
        if (random.nextBoolean()) {
            protectores.add(Map.of("codigo", "EDUCACION", "nombre", "Nivel educativo", "impacto", -4.0));
        }

        try {
            return objectMapper.writeValueAsString(protectores);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    // ============ Métodos de análisis ============

    private List<AnalisisRiesgoResponse.ComponenteRiesgo> construirComponentes(PerfilRiesgo perfil) {
        List<AnalisisRiesgoResponse.ComponenteRiesgo> componentes = new ArrayList<>();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Double> factores = objectMapper.readValue(
                    perfil.getFactoresRiesgo() != null ? perfil.getFactoresRiesgo() : "{}",
                    Map.class
            );

            for (Map.Entry<String, Double> entry : factores.entrySet()) {
                componentes.add(AnalisisRiesgoResponse.ComponenteRiesgo.builder()
                        .categoria(categorizarFactor(entry.getKey()))
                        .nombre(nombreFactor(entry.getKey()))
                        .puntuacion(((Number) entry.getValue()).doubleValue())
                        .pesoEnTotal(PESOS_FACTORES.getOrDefault(entry.getKey(), 0.1))
                        .descripcion(descripcionFactor(entry.getKey()))
                        .indicadores(List.of())
                        .build());
            }
        } catch (Exception e) {
            log.warn("Error parseando factores de riesgo", e);
        }

        return componentes;
    }

    private String categorizarFactor(String factor) {
        return switch (factor) {
            case "ANTECEDENTES_PENALES", "ASOCIACIONES_CRIMINALES" -> "CRIMINAL";
            case "ESTABILIDAD_LABORAL", "ESTABILIDAD_RESIDENCIAL" -> "SOCIOECONOMICO";
            case "HISTORIAL_COMUNICACIONES", "PATRON_MOVIMIENTO" -> "COMPORTAMENTAL";
            default -> "OTRO";
        };
    }

    private String nombreFactor(String factor) {
        return switch (factor) {
            case "ANTECEDENTES_PENALES" -> "Antecedentes Penales";
            case "ASOCIACIONES_CRIMINALES" -> "Asociaciones Criminales";
            case "ESTABILIDAD_LABORAL" -> "Estabilidad Laboral";
            case "ESTABILIDAD_RESIDENCIAL" -> "Estabilidad Residencial";
            case "HISTORIAL_COMUNICACIONES" -> "Patrón de Comunicaciones";
            case "PATRON_MOVIMIENTO" -> "Patrón de Movimiento";
            case "PERFIL_FINANCIERO" -> "Perfil Financiero";
            default -> factor;
        };
    }

    private String descripcionFactor(String factor) {
        return switch (factor) {
            case "ANTECEDENTES_PENALES" -> "Historial de delitos y condenas previas";
            case "ASOCIACIONES_CRIMINALES" -> "Vínculos con organizaciones o individuos de alto riesgo";
            case "ESTABILIDAD_LABORAL" -> "Consistencia en historial de empleo";
            case "ESTABILIDAD_RESIDENCIAL" -> "Permanencia en domicilio conocido";
            case "HISTORIAL_COMUNICACIONES" -> "Patrones de comunicación con contactos de riesgo";
            case "PATRON_MOVIMIENTO" -> "Frecuencia de visitas a zonas de alto riesgo";
            case "PERFIL_FINANCIERO" -> "Indicadores de actividad financiera inusual";
            default -> "Factor de riesgo evaluado";
        };
    }

    private AnalisisRiesgoResponse.GraficoRadar construirGraficoRadar(PerfilRiesgo perfil) {
        List<String> etiquetas = new ArrayList<>(PESOS_FACTORES.keySet().stream()
                .map(this::nombreFactor).toList());
        List<Double> valores = new ArrayList<>();
        List<Double> promedios = new ArrayList<>();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Double> factores = objectMapper.readValue(
                    perfil.getFactoresRiesgo() != null ? perfil.getFactoresRiesgo() : "{}",
                    Map.class
            );

            for (String key : PESOS_FACTORES.keySet()) {
                valores.add(factores.getOrDefault(key, 0.0));
                promedios.add(50.0); // Promedio simulado
            }
        } catch (Exception e) {
            log.warn("Error construyendo gráfico radar", e);
        }

        return AnalisisRiesgoResponse.GraficoRadar.builder()
                .etiquetas(etiquetas)
                .valores(valores)
                .valoresPromedio(promedios)
                .build();
    }

    private AnalisisRiesgoResponse.TendenciaHistorica construirTendenciaHistorica(Long idPerfil) {
        List<HistorialRiesgo> historial = historialRepository.findByIdPerfilRiesgoOrderByFechaCalculoDesc(idPerfil);

        List<LocalDateTime> fechas = new ArrayList<>();
        List<Double> puntuaciones = new ArrayList<>();
        List<String> niveles = new ArrayList<>();

        for (HistorialRiesgo h : historial) {
            fechas.add(h.getFechaCalculo());
            puntuaciones.add(h.getPuntuacionNueva());
            niveles.add(determinarNivel(h.getPuntuacionNueva()).name());
        }

        double cambio30Dias = 0;
        if (puntuaciones.size() >= 2) {
            cambio30Dias = puntuaciones.get(0) - puntuaciones.get(puntuaciones.size() - 1);
        }

        return AnalisisRiesgoResponse.TendenciaHistorica.builder()
                .fechas(fechas)
                .puntuaciones(puntuaciones)
                .niveles(niveles)
                .tendenciaGeneral(cambio30Dias > 5 ? "EMPEORANDO" : cambio30Dias < -5 ? "MEJORANDO" : "ESTABLE")
                .cambioUltimos30Dias(cambio30Dias)
                .build();
    }

    private AnalisisRiesgoResponse.RecomendacionesAccion generarRecomendaciones(PerfilRiesgo perfil) {
        List<AnalisisRiesgoResponse.Recomendacion> acciones = new ArrayList<>();
        String prioridad = "NORMAL";

        if (perfil.getNivelRiesgo() == PerfilRiesgo.NivelRiesgo.CRITICO ||
            perfil.getNivelRiesgo() == PerfilRiesgo.NivelRiesgo.MUY_ALTO) {
            prioridad = "URGENTE";
            acciones.add(AnalisisRiesgoResponse.Recomendacion.builder()
                    .tipo("VIGILANCIA")
                    .titulo("Establecer vigilancia activa")
                    .descripcion("Se recomienda monitoreo continuo de actividades y movimientos")
                    .prioridad("ALTA")
                    .responsable("Unidad de Inteligencia")
                    .build());
        }

        if (perfil.getNivelRiesgo() == PerfilRiesgo.NivelRiesgo.ALTO ||
            perfil.getNivelRiesgo() == PerfilRiesgo.NivelRiesgo.MUY_ALTO) {
            acciones.add(AnalisisRiesgoResponse.Recomendacion.builder()
                    .tipo("INVESTIGACION")
                    .titulo("Profundizar investigación de vínculos")
                    .descripcion("Analizar red de contactos y asociaciones")
                    .prioridad("MEDIA")
                    .responsable("Analista de Casos")
                    .build());
        }

        if (perfil.getTendencia() == PerfilRiesgo.Tendencia.EMPEORANDO) {
            acciones.add(AnalisisRiesgoResponse.Recomendacion.builder()
                    .tipo("ALERTA")
                    .titulo("Revisar cambios recientes")
                    .descripcion("El perfil muestra tendencia de empeoramiento, revisar eventos recientes")
                    .prioridad("ALTA")
                    .responsable("Supervisor")
                    .build());
        }

        String resumen = String.format(
                "Sujeto con nivel de riesgo %s (%.1f/100). %s",
                perfil.getNivelRiesgo().name(),
                perfil.getPuntuacionRiesgo(),
                acciones.isEmpty() ? "Sin acciones urgentes recomendadas." :
                        acciones.size() + " acciones recomendadas."
        );

        return AnalisisRiesgoResponse.RecomendacionesAccion.builder()
                .nivelPrioridad(prioridad)
                .acciones(acciones)
                .resumenEjecutivo(resumen)
                .build();
    }

    private AnalisisRiesgoResponse.MetricasComparativas calcularMetricasComparativas(PerfilRiesgo perfil) {
        Long menores = perfilRepository.contarConPuntuacionMenor(perfil.getPuntuacionRiesgo());
        Long total = perfilRepository.contarTotal();

        double percentil = total > 0 ? (menores.doubleValue() / total.doubleValue()) * 100 : 50;
        Double promedio = perfilRepository.calcularPromedioGeneral();

        return AnalisisRiesgoResponse.MetricasComparativas.builder()
                .percentilPoblacion(percentil)
                .promedioGrupoSimilar(promedio != null ? promedio : 50.0)
                .rankingRiesgo(total.intValue() - menores.intValue())
                .totalEnGrupo(total.intValue())
                .comparacionTexto(String.format(
                        "Este perfil tiene mayor riesgo que el %.0f%% de la población analizada",
                        percentil
                ))
                .build();
    }

    // ============ Métodos de alertas ============

    private void generarAlertasSiNecesario(PerfilRiesgo perfil) {
        if (perfil.getNivelRiesgo() == PerfilRiesgo.NivelRiesgo.CRITICO) {
            alertaRepository.save(AlertaRiesgo.builder()
                    .idPersona(perfil.getIdPersona())
                    .tipoAlerta(AlertaRiesgo.TipoAlerta.INCREMENTO_RIESGO)
                    .severidad(AlertaRiesgo.Severidad.CRITICA)
                    .titulo("Nivel de riesgo CRÍTICO detectado")
                    .descripcion("El análisis inicial indica un nivel de riesgo crítico que requiere atención inmediata")
                    .recomendacion("Revisar perfil completo y coordinar con unidad de inteligencia")
                    .build());
        }
    }

    private void generarAlertaCambioSignificativo(PerfilRiesgo perfil, Double anterior, Double nueva) {
        AlertaRiesgo.Severidad severidad = nueva > anterior ?
                AlertaRiesgo.Severidad.ALTA : AlertaRiesgo.Severidad.MEDIA;

        alertaRepository.save(AlertaRiesgo.builder()
                .idPersona(perfil.getIdPersona())
                .tipoAlerta(AlertaRiesgo.TipoAlerta.CAMBIO_COMPORTAMIENTO)
                .severidad(severidad)
                .titulo("Cambio significativo en perfil de riesgo")
                .descripcion(String.format("Puntuación cambió de %.1f a %.1f (%.1f puntos)",
                        anterior, nueva, nueva - anterior))
                .recomendacion("Revisar eventos recientes que puedan explicar el cambio")
                .build());
    }

    private PerfilRiesgoResponse convertirAResponse(PerfilRiesgo perfil) {
        return PerfilRiesgoResponse.fromEntity(perfil, "Persona " + perfil.getIdPersona());
    }

    // ============ Generación de datos demo ============

    @Override
    public void generarDatosDemo(int cantidadPerfiles) {
        log.info("Generando {} perfiles de riesgo demo...", cantidadPerfiles);
        Random random = new Random();

        for (int i = 1; i <= cantidadPerfiles; i++) {
            Long idPersona = (long) i;

            // Verificar si ya existe
            if (perfilRepository.findByIdPersona(idPersona).isPresent()) {
                continue;
            }

            // Calcular riesgo para esta persona
            calcularRiesgo(idPersona);

            // Generar algunas alertas aleatorias
            if (random.nextInt(10) < 3) { // 30% de personas con alertas
                generarAlertaDemo(idPersona, random);
            }
        }

        log.info("Se generaron perfiles de riesgo para {} personas", cantidadPerfiles);
    }

    private void generarAlertaDemo(Long idPersona, Random random) {
        AlertaRiesgo.TipoAlerta[] tipos = AlertaRiesgo.TipoAlerta.values();
        AlertaRiesgo.Severidad[] severidades = AlertaRiesgo.Severidad.values();

        AlertaRiesgo.TipoAlerta tipo = tipos[random.nextInt(tipos.length)];
        AlertaRiesgo.Severidad severidad = severidades[random.nextInt(severidades.length)];

        String titulo = switch (tipo) {
            case INCREMENTO_RIESGO -> "Incremento en puntuación de riesgo detectado";
            case PATRON_ANOMALO -> "Patrón de comportamiento anómalo identificado";
            case NUEVA_ASOCIACION_CRIMINAL -> "Nueva asociación con individuo de alto riesgo";
            case REINCIDENCIA_PROBABLE -> "Indicadores de posible reincidencia";
            case ACTIVIDAD_SOSPECHOSA -> "Actividad sospechosa reportada";
            case UBICACION_RIESGO -> "Presencia frecuente en zona de alto riesgo";
            case COMUNICACION_INUSUAL -> "Patrón de comunicación inusual detectado";
            case CAMBIO_COMPORTAMIENTO -> "Cambio significativo en comportamiento";
            case PROXIMIDAD_OBJETIVO -> "Proximidad detectada con objetivo de interés";
            case CORRELACION_DETECTADA -> "Correlación temporal con eventos relevantes";
        };

        alertaRepository.save(AlertaRiesgo.builder()
                .idPersona(idPersona)
                .tipoAlerta(tipo)
                .severidad(severidad)
                .titulo(titulo)
                .descripcion("Alerta generada automáticamente por el sistema de análisis de riesgo")
                .recomendacion("Revisar perfil completo y tomar acciones según protocolo")
                .fechaGeneracion(LocalDateTime.now().minusDays(random.nextInt(30)))
                .activa(random.nextBoolean())
                .build());
    }
}
