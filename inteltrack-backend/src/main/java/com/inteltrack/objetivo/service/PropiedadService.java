package com.inteltrack.objetivo.service;

import com.inteltrack.objetivo.dto.PropiedadRequest;
import com.inteltrack.objetivo.dto.PropiedadResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de propiedades.
 */
public interface PropiedadService {

    /**
     * Crea una nueva propiedad.
     */
    PropiedadResponse crear(PropiedadRequest request);

    /**
     * Actualiza una propiedad existente.
     */
    PropiedadResponse actualizar(Long id, PropiedadRequest request);

    /**
     * Obtiene una propiedad por su ID.
     */
    PropiedadResponse obtenerPorId(Long id);

    /**
     * Lista todas las propiedades con paginación.
     */
    Page<PropiedadResponse> listar(Pageable pageable);

    /**
     * Busca propiedades por término (dirección, ciudad, número catastral).
     */
    Page<PropiedadResponse> buscar(String termino, Pageable pageable);

    /**
     * Obtiene propiedades de una persona.
     */
    List<PropiedadResponse> obtenerPorPropietario(Long propietarioId);

    /**
     * Obtiene propiedades de una empresa.
     */
    List<PropiedadResponse> obtenerPorEmpresa(Long empresaId);

    /**
     * Elimina una propiedad.
     */
    void eliminar(Long id);

    /**
     * Cuenta el total de propiedades registradas.
     */
    long contarTotal();
}
