package com.inteltrack.facial.service;

import com.inteltrack.facial.dto.BusquedaFacialResponse;
import com.inteltrack.facial.dto.ComparacionFacialResponse;
import com.inteltrack.facial.dto.PerfilFacialResponse;
import com.inteltrack.facial.entity.PerfilFacial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface FacialService {

    // Perfiles faciales
    PerfilFacialResponse crearPerfil(Long idPersona, String urlImagen, String fuenteImagen);
    PerfilFacialResponse obtenerPorId(Long id);
    List<PerfilFacialResponse> obtenerPorPersona(Long idPersona);
    Page<PerfilFacialResponse> obtenerTodos(Pageable pageable);
    void desactivarPerfil(Long id);
    PerfilFacialResponse generarEmbedding(Long idPerfil);

    // Comparación 1:1
    ComparacionFacialResponse compararPerfiles(Long idPerfil1, Long idPerfil2, String realizadoPor);
    ComparacionFacialResponse compararConImagen(Long idPerfil, String urlImagenConsulta, String realizadoPor);

    // Búsqueda 1:N
    BusquedaFacialResponse buscarEnBaseDatos(String urlImagenConsulta, Double umbralSimilitud, String realizadoPor);
    BusquedaFacialResponse buscarSimilares(Long idPerfil, Double umbralSimilitud, int limite);

    // Historial
    List<ComparacionFacialResponse> obtenerHistorialComparaciones(Long idPerfil);
    Page<BusquedaFacialResponse> obtenerHistorialBusquedas(Pageable pageable);
    List<ComparacionFacialResponse> obtenerCoincidenciasRecientes();

    // Estadísticas
    Map<String, Object> obtenerEstadisticas();

    // Datos demo
    void generarDatosDemo(int cantidadPerfiles);
}
