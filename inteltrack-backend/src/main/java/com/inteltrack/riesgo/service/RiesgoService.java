package com.inteltrack.riesgo.service;

import com.inteltrack.riesgo.dto.AlertaRiesgoResponse;
import com.inteltrack.riesgo.dto.AnalisisRiesgoResponse;
import com.inteltrack.riesgo.dto.PerfilRiesgoResponse;
import com.inteltrack.riesgo.entity.AlertaRiesgo;
import com.inteltrack.riesgo.entity.PerfilRiesgo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface RiesgoService {

    // Perfiles de riesgo
    PerfilRiesgoResponse obtenerPerfilPorPersona(Long idPersona);
    PerfilRiesgoResponse calcularRiesgo(Long idPersona);
    PerfilRiesgoResponse recalcularRiesgo(Long idPersona);
    AnalisisRiesgoResponse obtenerAnalisisCompleto(Long idPersona);

    // Listados y búsquedas
    Page<PerfilRiesgoResponse> obtenerPerfilesAltoRiesgo(Pageable pageable);
    List<PerfilRiesgoResponse> obtenerPorNivelRiesgo(PerfilRiesgo.NivelRiesgo nivel);
    List<PerfilRiesgoResponse> obtenerEmpeorando();
    Page<PerfilRiesgoResponse> obtenerTodos(Pageable pageable);

    // Alertas
    List<AlertaRiesgoResponse> obtenerAlertasPersona(Long idPersona);
    List<AlertaRiesgoResponse> obtenerAlertasActivas();
    Page<AlertaRiesgoResponse> obtenerAlertasActivas(Pageable pageable);
    List<AlertaRiesgoResponse> obtenerAlertasCriticas();
    AlertaRiesgoResponse atenderAlerta(Long idAlerta, String atendidaPor);

    // Estadísticas
    Map<String, Object> obtenerEstadisticasGenerales();
    Map<String, Long> contarPorNivelRiesgo();

    // Generación de datos demo
    void generarDatosDemo(int cantidadPerfiles);
}
