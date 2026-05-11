package com.inteltrack.facial.service;

import com.inteltrack.config.exception.RecursoNoEncontradoException;
import com.inteltrack.facial.dto.BusquedaFacialResponse;
import com.inteltrack.facial.dto.ComparacionFacialResponse;
import com.inteltrack.facial.dto.PerfilFacialResponse;
import com.inteltrack.facial.entity.BusquedaFacial;
import com.inteltrack.facial.entity.ComparacionFacial;
import com.inteltrack.facial.entity.PerfilFacial;
import com.inteltrack.facial.repository.BusquedaFacialRepository;
import com.inteltrack.facial.repository.ComparacionFacialRepository;
import com.inteltrack.facial.repository.PerfilFacialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FacialServiceImpl implements FacialService {

    private final PerfilFacialRepository perfilRepository;
    private final ComparacionFacialRepository comparacionRepository;
    private final BusquedaFacialRepository busquedaRepository;

    private static final int EMBEDDING_DIMENSION = 512; // Dimensión del vector facial
    private static final double UMBRAL_COINCIDENCIA_DEFAULT = 75.0;
    private static final String ALGORITMO_SIMULADO = "FaceNet-Simulado-v1.0";

    // URLs de imágenes de ejemplo para demo (ficticias)
    private static final String[] FUENTES_IMAGEN = {
            "CCTV Municipal", "Documento de Identidad", "Red Social",
            "Cámara de Seguridad", "Interpol", "Registro Civil", "Fotografía Judicial"
    };

    @Override
    public PerfilFacialResponse crearPerfil(Long idPersona, String urlImagen, String fuenteImagen) {
        PerfilFacial perfil = PerfilFacial.builder()
                .idPersona(idPersona)
                .urlImagen(urlImagen)
                .fuenteImagen(fuenteImagen)
                .calidadImagen(evaluarCalidadImagen())
                .anguloRostro(PerfilFacial.AnguloRostro.FRONTAL)
                .iluminacion(PerfilFacial.Iluminacion.BUENA)
                .fechaCaptura(LocalDateTime.now())
                .activo(true)
                .embeddingFacial(generarEmbeddingSimulado(idPersona))
                .build();

        perfil = perfilRepository.save(perfil);
        log.info("Perfil facial creado para persona {}", idPersona);

        return PerfilFacialResponse.fromEntity(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilFacialResponse obtenerPorId(Long id) {
        return perfilRepository.findById(id)
                .map(PerfilFacialResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil facial no encontrado: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilFacialResponse> obtenerPorPersona(Long idPersona) {
        return perfilRepository.findByIdPersonaAndActivoTrue(idPersona).stream()
                .map(PerfilFacialResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilFacialResponse> obtenerTodos(Pageable pageable) {
        return perfilRepository.findByActivoTrue(pageable)
                .map(PerfilFacialResponse::fromEntity);
    }

    @Override
    public void desactivarPerfil(Long id) {
        PerfilFacial perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil facial no encontrado: " + id));

        perfil.setActivo(false);
        perfilRepository.save(perfil);
        log.info("Perfil facial {} desactivado", id);
    }

    @Override
    public PerfilFacialResponse generarEmbedding(Long idPerfil) {
        PerfilFacial perfil = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil facial no encontrado: " + idPerfil));

        // Simular generación de embedding
        perfil.setEmbeddingFacial(generarEmbeddingSimulado(perfil.getIdPersona()));
        perfil = perfilRepository.save(perfil);

        log.info("Embedding generado para perfil {}", idPerfil);
        return PerfilFacialResponse.fromEntity(perfil);
    }

    @Override
    public ComparacionFacialResponse compararPerfiles(Long idPerfil1, Long idPerfil2, String realizadoPor) {
        PerfilFacial perfil1 = perfilRepository.findById(idPerfil1)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil referencia no encontrado: " + idPerfil1));
        PerfilFacial perfil2 = perfilRepository.findById(idPerfil2)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil a comparar no encontrado: " + idPerfil2));

        long inicio = System.currentTimeMillis();

        // Calcular similitud simulada
        double similitud = calcularSimilitudSimulada(perfil1, perfil2);
        boolean esCoincidencia = similitud >= UMBRAL_COINCIDENCIA_DEFAULT;

        ComparacionFacial comparacion = ComparacionFacial.builder()
                .idPerfilReferencia(idPerfil1)
                .idPerfilComparado(idPerfil2)
                .porcentajeSimilitud(similitud)
                .esCoincidencia(esCoincidencia)
                .umbralUtilizado(UMBRAL_COINCIDENCIA_DEFAULT)
                .tiempoProcesamientoMs((int) (System.currentTimeMillis() - inicio))
                .algoritmoUtilizado(ALGORITMO_SIMULADO)
                .realizadoPor(realizadoPor)
                .metadataResultado(generarMetadataComparacion(similitud))
                .build();

        comparacion = comparacionRepository.save(comparacion);
        log.info("Comparación facial 1:1 completada. Similitud: {}%", String.format("%.2f", similitud));

        return ComparacionFacialResponse.fromEntity(comparacion);
    }

    @Override
    public ComparacionFacialResponse compararConImagen(Long idPerfil, String urlImagenConsulta, String realizadoPor) {
        PerfilFacial perfil = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil no encontrado: " + idPerfil));

        long inicio = System.currentTimeMillis();

        // Simular comparación con imagen externa
        Random random = new Random(urlImagenConsulta.hashCode());
        double similitud = 30 + random.nextDouble() * 70; // 30-100%
        boolean esCoincidencia = similitud >= UMBRAL_COINCIDENCIA_DEFAULT;

        ComparacionFacial comparacion = ComparacionFacial.builder()
                .idPerfilReferencia(idPerfil)
                .urlImagenConsulta(urlImagenConsulta)
                .porcentajeSimilitud(similitud)
                .esCoincidencia(esCoincidencia)
                .umbralUtilizado(UMBRAL_COINCIDENCIA_DEFAULT)
                .tiempoProcesamientoMs((int) (System.currentTimeMillis() - inicio))
                .algoritmoUtilizado(ALGORITMO_SIMULADO)
                .realizadoPor(realizadoPor)
                .build();

        comparacion = comparacionRepository.save(comparacion);
        return ComparacionFacialResponse.fromEntity(comparacion);
    }

    @Override
    public BusquedaFacialResponse buscarEnBaseDatos(String urlImagenConsulta, Double umbralSimilitud, String realizadoPor) {
        double umbral = umbralSimilitud != null ? umbralSimilitud : UMBRAL_COINCIDENCIA_DEFAULT;
        long inicio = System.currentTimeMillis();

        List<PerfilFacial> perfiles = perfilRepository.findConEmbedding();
        List<BusquedaFacialResponse.ResultadoBusqueda> resultados = new ArrayList<>();

        Long mejorId = null;
        double mejorSimilitud = 0;
        int coincidencias = 0;

        // Simular búsqueda contra todos los perfiles
        Random random = new Random(urlImagenConsulta.hashCode());

        int ranking = 0;
        for (PerfilFacial perfil : perfiles) {
            // Similitud simulada basada en hash de imagen y persona
            double similitud = calcularSimilitudBusqueda(urlImagenConsulta, perfil, random);

            if (similitud >= umbral) {
                coincidencias++;
                ranking++;

                resultados.add(BusquedaFacialResponse.ResultadoBusqueda.builder()
                        .idPerfil(perfil.getId())
                        .idPersona(perfil.getIdPersona())
                        .nombrePersona("Persona " + perfil.getIdPersona())
                        .urlImagen(perfil.getUrlImagen())
                        .porcentajeSimilitud(similitud)
                        .nivelConfianza(determinarNivelConfianza(similitud))
                        .esCoincidencia(true)
                        .ranking(ranking)
                        .build());
            }

            if (similitud > mejorSimilitud) {
                mejorSimilitud = similitud;
                mejorId = perfil.getId();
            }
        }

        // Ordenar por similitud
        resultados.sort((a, b) -> Double.compare(b.porcentajeSimilitud(), a.porcentajeSimilitud()));

        int tiempoTotal = (int) (System.currentTimeMillis() - inicio);

        // Guardar búsqueda
        BusquedaFacial busqueda = BusquedaFacial.builder()
                .urlImagenConsulta(urlImagenConsulta)
                .totalComparaciones(perfiles.size())
                .coincidenciasEncontradas(coincidencias)
                .mejorCoincidenciaId(mejorId)
                .mejorSimilitud(mejorSimilitud)
                .tiempoTotalMs(tiempoTotal)
                .realizadoPor(realizadoPor)
                .build();

        busqueda = busquedaRepository.save(busqueda);

        // Calcular estadísticas
        DoubleSummaryStatistics stats = resultados.stream()
                .mapToDouble(BusquedaFacialResponse.ResultadoBusqueda::porcentajeSimilitud)
                .summaryStatistics();

        BusquedaFacialResponse.EstadisticasBusqueda estadisticas = BusquedaFacialResponse.EstadisticasBusqueda.builder()
                .similitudPromedio(stats.getCount() > 0 ? stats.getAverage() : 0)
                .similitudMaxima(stats.getCount() > 0 ? stats.getMax() : 0)
                .similitudMinima(stats.getCount() > 0 ? stats.getMin() : 0)
                .perfilesAnalizados(perfiles.size())
                .tiempoPorPerfil(perfiles.isEmpty() ? 0.0 : (double) tiempoTotal / perfiles.size())
                .build();

        log.info("Búsqueda facial 1:N completada. {} coincidencias de {} perfiles", coincidencias, perfiles.size());

        return BusquedaFacialResponse.builder()
                .id(busqueda.getId())
                .urlImagenConsulta(urlImagenConsulta)
                .totalComparaciones(perfiles.size())
                .coincidenciasEncontradas(coincidencias)
                .resultados(resultados)
                .mejorCoincidenciaId(mejorId)
                .mejorSimilitud(mejorSimilitud)
                .mejorCoincidenciaNombre(mejorId != null ? "Persona " + mejorId : null)
                .tiempoTotalMs(tiempoTotal)
                .fechaBusqueda(busqueda.getFechaBusqueda())
                .realizadoPor(realizadoPor)
                .estadisticas(estadisticas)
                .build();
    }

    @Override
    public BusquedaFacialResponse buscarSimilares(Long idPerfil, Double umbralSimilitud, int limite) {
        PerfilFacial perfilReferencia = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNoEncontradoException("Perfil no encontrado: " + idPerfil));

        return buscarEnBaseDatos(perfilReferencia.getUrlImagen(), umbralSimilitud, "Sistema");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComparacionFacialResponse> obtenerHistorialComparaciones(Long idPerfil) {
        return comparacionRepository.findByIdPerfilReferenciaOrderByFechaComparacionDesc(idPerfil).stream()
                .map(ComparacionFacialResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BusquedaFacialResponse> obtenerHistorialBusquedas(Pageable pageable) {
        return busquedaRepository.findAllByOrderByFechaBusquedaDesc(pageable)
                .map(BusquedaFacialResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComparacionFacialResponse> obtenerCoincidenciasRecientes() {
        return comparacionRepository.findRecientes(LocalDateTime.now().minusDays(7)).stream()
                .filter(ComparacionFacial::getEsCoincidencia)
                .map(ComparacionFacialResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalPerfiles", perfilRepository.contarActivos());
        stats.put("perfilesConEmbedding", perfilRepository.contarConEmbedding());
        stats.put("totalComparaciones", comparacionRepository.contarTotal());
        stats.put("totalCoincidencias", comparacionRepository.contarCoincidencias());
        stats.put("totalBusquedas", busquedaRepository.contarTotalBusquedas());
        stats.put("tiempoPromedioComparacionMs", comparacionRepository.calcularTiempoPromedioMs());
        stats.put("tiempoPromedioBusquedaMs", busquedaRepository.calcularTiempoPromedioMs());
        stats.put("promedioSimilitudCoincidencias", comparacionRepository.calcularPromedioCoincidencias());

        // Distribución por calidad
        Map<String, Long> porCalidad = new HashMap<>();
        perfilRepository.contarPorCalidad().forEach(row ->
            porCalidad.put(
                row[0] != null ? ((PerfilFacial.CalidadImagen) row[0]).name() : "DESCONOCIDA",
                (Long) row[1]
            )
        );
        stats.put("distribucionPorCalidad", porCalidad);

        return stats;
    }

    // ============ Métodos de simulación ============

    private byte[] generarEmbeddingSimulado(Long idPersona) {
        // Generar vector de características simulado (512 dimensiones, tipo float)
        Random random = new Random(idPersona);
        ByteBuffer buffer = ByteBuffer.allocate(EMBEDDING_DIMENSION * 4); // 4 bytes por float

        for (int i = 0; i < EMBEDDING_DIMENSION; i++) {
            float valor = (float) (random.nextGaussian() * 0.1); // Distribución normal
            buffer.putFloat(valor);
        }

        return buffer.array();
    }

    private double calcularSimilitudSimulada(PerfilFacial perfil1, PerfilFacial perfil2) {
        // Si son de la misma persona, alta similitud
        if (Objects.equals(perfil1.getIdPersona(), perfil2.getIdPersona())) {
            return 85 + new Random().nextDouble() * 15; // 85-100%
        }

        // Similitud aleatoria pero consistente
        long seed = perfil1.getId() * 31 + perfil2.getId();
        Random random = new Random(seed);
        return 20 + random.nextDouble() * 55; // 20-75%
    }

    private double calcularSimilitudBusqueda(String urlImagen, PerfilFacial perfil, Random random) {
        // Simular detección de rostro similar basándose en hash
        int hashImagen = urlImagen.hashCode();
        int hashPerfil = perfil.getId().hashCode();

        // 10% de probabilidad de coincidencia alta
        if (Math.abs(hashImagen % 10) == Math.abs(hashPerfil % 10)) {
            return 70 + random.nextDouble() * 30; // 70-100%
        }

        return 20 + random.nextDouble() * 50; // 20-70%
    }

    private PerfilFacial.CalidadImagen evaluarCalidadImagen() {
        // Simular evaluación de calidad
        Random random = new Random();
        int valor = random.nextInt(100);

        if (valor < 10) return PerfilFacial.CalidadImagen.EXCELENTE;
        if (valor < 40) return PerfilFacial.CalidadImagen.BUENA;
        if (valor < 70) return PerfilFacial.CalidadImagen.ACEPTABLE;
        if (valor < 90) return PerfilFacial.CalidadImagen.BAJA;
        return PerfilFacial.CalidadImagen.MUY_BAJA;
    }

    private String determinarNivelConfianza(double similitud) {
        if (similitud >= 95) return "MUY_ALTO";
        if (similitud >= 85) return "ALTO";
        if (similitud >= 70) return "MEDIO";
        if (similitud >= 50) return "BAJO";
        return "MUY_BAJO";
    }

    private String generarMetadataComparacion(double similitud) {
        return String.format(
            "{\"algoritmo\":\"%s\",\"version\":\"1.0\",\"confianza\":\"%.2f\",\"caracteristicas_detectadas\":128}",
            ALGORITMO_SIMULADO, similitud / 100
        );
    }

    @Override
    public void generarDatosDemo(int cantidadPerfiles) {
        log.info("Generando {} perfiles faciales demo...", cantidadPerfiles);
        Random random = new Random();

        for (int i = 1; i <= cantidadPerfiles; i++) {
            Long idPersona = (long) ((i - 1) % 50 + 1); // Distribuir entre 50 personas

            String fuente = FUENTES_IMAGEN[random.nextInt(FUENTES_IMAGEN.length)];
            String urlImagen = String.format("/images/facial/persona_%d_img_%d.jpg", idPersona, i);

            crearPerfil(idPersona, urlImagen, fuente);

            // Generar algunas comparaciones
            if (random.nextInt(10) < 3 && i > 1) {
                Long otroPerfilId = (long) (random.nextInt(i - 1) + 1);
                try {
                    compararPerfiles((long) i, otroPerfilId, "Sistema Demo");
                } catch (Exception e) {
                    // Ignorar errores en demo
                }
            }
        }

        // Generar algunas búsquedas
        for (int i = 0; i < 10; i++) {
            String urlConsulta = String.format("/images/consulta/busqueda_%d.jpg", i);
            buscarEnBaseDatos(urlConsulta, UMBRAL_COINCIDENCIA_DEFAULT, "Sistema Demo");
        }

        log.info("Se generaron {} perfiles faciales demo", cantidadPerfiles);
    }
}
