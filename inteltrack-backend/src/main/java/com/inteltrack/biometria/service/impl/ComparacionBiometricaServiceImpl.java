package com.inteltrack.biometria.service.impl;

import com.inteltrack.biometria.dto.ComparacionBiometricaResponse;
import com.inteltrack.biometria.dto.ComparacionRequest;
import com.inteltrack.biometria.entity.ComparacionBiometrica;
import com.inteltrack.biometria.entity.HuellaDactilar;
import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.entity.TipoBiometria;
import com.inteltrack.biometria.repository.ComparacionBiometricaRepository;
import com.inteltrack.biometria.repository.HuellaDactilarRepository;
import com.inteltrack.biometria.repository.PerfilAdnRepository;
import com.inteltrack.biometria.service.ComparacionBiometricaService;
import com.inteltrack.config.exception.BiometriaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de comparaciones biométricas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ComparacionBiometricaServiceImpl implements ComparacionBiometricaService {

    private final ComparacionBiometricaRepository comparacionRepository;
    private final HuellaDactilarRepository huellaRepository;
    private final PerfilAdnRepository adnRepository;

    private static final BigDecimal UMBRAL_HUELLA_DEFAULT = new BigDecimal("85.00");
    private static final BigDecimal UMBRAL_ADN_DEFAULT = new BigDecimal("90.00");

    @Override
    public ComparacionBiometricaResponse realizarComparacion(ComparacionRequest request, String usuario) {
        log.info("Realizando comparación biométrica tipo: {}", request.tipoBiometria());
        long inicio = System.currentTimeMillis();

        BigDecimal umbral = request.umbral();
        BigDecimal porcentajeCoincidencia;

        switch (request.tipoBiometria()) {
            case HUELLA_DACTILAR -> {
                if (umbral == null) umbral = UMBRAL_HUELLA_DEFAULT;
                porcentajeCoincidencia = compararHuellas(request.idMuestra1(), request.idMuestra2());
            }
            case ADN -> {
                if (umbral == null) umbral = UMBRAL_ADN_DEFAULT;
                porcentajeCoincidencia = compararAdn(request.idMuestra1(), request.idMuestra2());
            }
            default -> throw new BiometriaException("Tipo de biometría no soportado: " + request.tipoBiometria());
        }

        long tiempoProceso = System.currentTimeMillis() - inicio;

        ComparacionBiometrica comparacion = ComparacionBiometrica.builder()
                .tipoBiometria(request.tipoBiometria())
                .idMuestra1(request.idMuestra1())
                .idMuestra2(request.idMuestra2())
                .porcentajeCoincidencia(porcentajeCoincidencia)
                .esCoincidencia(porcentajeCoincidencia.compareTo(umbral) >= 0)
                .umbralUtilizado(umbral)
                .algoritmo(getAlgoritmo(request.tipoBiometria()))
                .fechaComparacion(LocalDateTime.now())
                .realizadoPor(usuario)
                .tiempoProcesoMs((int) tiempoProceso)
                .notas(request.notas())
                .validado(false)
                .build();

        comparacion = comparacionRepository.save(comparacion);
        log.info("Comparación completada - ID: {}, Coincidencia: {}%, Es match: {}",
                comparacion.getId(), porcentajeCoincidencia, comparacion.getEsCoincidencia());

        return ComparacionBiometricaResponse.fromEntity(comparacion);
    }

    private BigDecimal compararHuellas(Long idHuella1, Long idHuella2) {
        HuellaDactilar huella1 = huellaRepository.findById(idHuella1)
                .orElseThrow(() -> new BiometriaException("Huella no encontrada con ID: " + idHuella1));
        HuellaDactilar huella2 = huellaRepository.findById(idHuella2)
                .orElseThrow(() -> new BiometriaException("Huella no encontrada con ID: " + idHuella2));

        // Simulación de comparación de huellas basada en hash
        return calcularSimilitudHash(huella1.getHashMinutiae(), huella2.getHashMinutiae());
    }

    private BigDecimal compararAdn(Long idPerfil1, Long idPerfil2) {
        PerfilAdn perfil1 = adnRepository.findById(idPerfil1)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con ID: " + idPerfil1));
        PerfilAdn perfil2 = adnRepository.findById(idPerfil2)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con ID: " + idPerfil2));

        // Simulación de comparación de ADN basada en loci STR
        return calcularSimilitudLoci(perfil1.getLociStr(), perfil2.getLociStr());
    }

    private BigDecimal calcularSimilitudHash(String hash1, String hash2) {
        // Simulación: comparación de caracteres comunes
        if (hash1 == null || hash2 == null) return BigDecimal.ZERO;
        if (hash1.equals(hash2)) return new BigDecimal("100.00");

        int maxLen = Math.max(hash1.length(), hash2.length());
        int matches = 0;
        int minLen = Math.min(hash1.length(), hash2.length());

        for (int i = 0; i < minLen; i++) {
            if (hash1.charAt(i) == hash2.charAt(i)) matches++;
        }

        return new BigDecimal(matches * 100.0 / maxLen).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularSimilitudLoci(String loci1, String loci2) {
        // Simulación: comparación de marcadores STR
        if (loci1 == null || loci2 == null) return BigDecimal.ZERO;
        if (loci1.equals(loci2)) return new BigDecimal("100.00");

        String[] marcadores1 = loci1.split(";");
        String[] marcadores2 = loci2.split(";");

        int totalMarcadores = Math.max(marcadores1.length, marcadores2.length);
        int coincidencias = 0;

        for (String m1 : marcadores1) {
            for (String m2 : marcadores2) {
                if (m1.trim().equalsIgnoreCase(m2.trim())) {
                    coincidencias++;
                    break;
                }
            }
        }

        return new BigDecimal(coincidencias * 100.0 / totalMarcadores).setScale(2, RoundingMode.HALF_UP);
    }

    private String getAlgoritmo(TipoBiometria tipo) {
        return switch (tipo) {
            case HUELLA_DACTILAR -> "Minutiae-Hash-Comparison";
            case ADN -> "STR-Loci-Matching";
            case FACIAL -> "Deep-Face-Recognition";
            case IRIS -> "IrisCode-Comparison";
            case VOZ -> "Voice-Print-Analysis";
        };
    }

    @Override
    @Transactional(readOnly = true)
    public ComparacionBiometricaResponse obtenerPorId(Long id) {
        log.debug("Obteniendo comparación con ID: {}", id);

        ComparacionBiometrica comparacion = comparacionRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Comparación no encontrada con ID: " + id));

        return ComparacionBiometricaResponse.fromEntity(comparacion);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparacionBiometricaResponse> listar(Pageable pageable) {
        log.debug("Listando comparaciones biométricas");
        return comparacionRepository.findAll(pageable)
                .map(ComparacionBiometricaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparacionBiometricaResponse> listarPorTipo(TipoBiometria tipo, Pageable pageable) {
        log.debug("Listando comparaciones por tipo: {}", tipo);
        return comparacionRepository.findByTipoBiometria(tipo, pageable)
                .map(ComparacionBiometricaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparacionBiometricaResponse> listarCoincidencias(Pageable pageable) {
        log.debug("Listando coincidencias positivas");
        return comparacionRepository.findByEsCoincidenciaTrue(pageable)
                .map(ComparacionBiometricaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparacionBiometricaResponse> listarPendientesValidacion(Pageable pageable) {
        log.debug("Listando comparaciones pendientes de validación");
        return comparacionRepository.findByValidadoFalse(pageable)
                .map(ComparacionBiometricaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComparacionBiometricaResponse> obtenerPorMuestra(Long idMuestra) {
        log.debug("Obteniendo comparaciones de muestra ID: {}", idMuestra);
        return comparacionRepository.findByMuestra(idMuestra)
                .stream()
                .map(ComparacionBiometricaResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComparacionBiometricaResponse> obtenerPorRangoFechas(
            LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        log.debug("Obteniendo comparaciones entre {} y {}", desde, hasta);
        return comparacionRepository.findByRangoFechas(desde, hasta, pageable)
                .map(ComparacionBiometricaResponse::fromEntity);
    }

    @Override
    public ComparacionBiometricaResponse validarComparacion(Long id, String validadoPor) {
        log.info("Validando comparación ID: {} por: {}", id, validadoPor);

        ComparacionBiometrica comparacion = comparacionRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Comparación no encontrada con ID: " + id));

        comparacion.setValidado(true);
        comparacion.setValidadoPor(validadoPor);
        comparacion.setFechaValidacion(LocalDateTime.now());

        comparacion = comparacionRepository.save(comparacion);
        log.info("Comparación {} validada por {}", id, validadoPor);

        return ComparacionBiometricaResponse.fromEntity(comparacion);
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando comparación con ID: {}", id);

        if (!comparacionRepository.existsById(id)) {
            throw new BiometriaException("Comparación no encontrada con ID: " + id);
        }

        comparacionRepository.deleteById(id);
        log.info("Comparación eliminada: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return comparacionRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarCoincidencias() {
        return comparacionRepository.countCoincidencias();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPendientesValidacion() {
        return comparacionRepository.countPendientesValidacion();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<TipoBiometria, Long> contarPorTipo() {
        List<Object[]> resultados = comparacionRepository.countByTipoBiometria();
        Map<TipoBiometria, Long> mapa = new HashMap<>();

        for (Object[] row : resultados) {
            TipoBiometria tipo = (TipoBiometria) row[0];
            Long cantidad = ((Number) row[1]).longValue();
            mapa.put(tipo, cantidad);
        }

        return mapa;
    }

    @Override
    @Transactional(readOnly = true)
    public Double promedioCoincidencias() {
        return comparacionRepository.promedioCoincidencias();
    }
}
