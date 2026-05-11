package com.inteltrack.biometria.service;

import com.inteltrack.biometria.dto.ComparacionBiometricaResponse;
import com.inteltrack.biometria.dto.ComparacionRequest;
import com.inteltrack.biometria.entity.TipoBiometria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Servicio para gestión de comparaciones biométricas.
 */
public interface ComparacionBiometricaService {

    /**
     * Realiza una comparación biométrica entre dos muestras.
     */
    ComparacionBiometricaResponse realizarComparacion(ComparacionRequest request, String usuario);

    ComparacionBiometricaResponse obtenerPorId(Long id);

    Page<ComparacionBiometricaResponse> listar(Pageable pageable);

    Page<ComparacionBiometricaResponse> listarPorTipo(TipoBiometria tipo, Pageable pageable);

    Page<ComparacionBiometricaResponse> listarCoincidencias(Pageable pageable);

    Page<ComparacionBiometricaResponse> listarPendientesValidacion(Pageable pageable);

    List<ComparacionBiometricaResponse> obtenerPorMuestra(Long idMuestra);

    Page<ComparacionBiometricaResponse> obtenerPorRangoFechas(
            LocalDateTime desde, LocalDateTime hasta, Pageable pageable);

    /**
     * Valida una comparación biométrica.
     */
    ComparacionBiometricaResponse validarComparacion(Long id, String validadoPor);

    void eliminar(Long id);

    // Estadísticas
    long contarTotal();

    long contarCoincidencias();

    long contarPendientesValidacion();

    Map<TipoBiometria, Long> contarPorTipo();

    Double promedioCoincidencias();
}
