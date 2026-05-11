package com.inteltrack.objetivo.service;

import com.inteltrack.objetivo.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de personas objetivo.
 */
public interface PersonaService {

    /**
     * Crea una nueva persona.
     */
    PersonaResponse crear(PersonaRequest request);

    /**
     * Actualiza una persona existente.
     */
    PersonaResponse actualizar(Long id, PersonaRequest request);

    /**
     * Obtiene una persona por su ID con información completa.
     */
    PersonaResponse obtenerPorId(Long id);

    /**
     * Obtiene una persona por su cédula.
     */
    PersonaResponse obtenerPorCedula(String cedula);

    /**
     * Lista todas las personas con paginación.
     */
    Page<PersonaListResponse> listar(Pageable pageable);

    /**
     * Busca personas por término (nombre, cédula, alias).
     */
    Page<PersonaListResponse> buscar(String termino, Pageable pageable);

    /**
     * Busca personas usando la función de BD fn_buscar_persona.
     */
    List<PersonaListResponse> buscarAvanzado(String termino, Integer limite);

    /**
     * Elimina una persona (soft delete o hard delete según configuración).
     */
    void eliminar(Long id);

    /**
     * Agrega un alias a una persona.
     */
    AliasResponse agregarAlias(Long personaId, String alias, String contexto);

    /**
     * Elimina un alias de una persona.
     */
    void eliminarAlias(Long aliasId);

    /**
     * Obtiene los alias de una persona.
     */
    List<AliasResponse> obtenerAlias(Long personaId);

    /**
     * Agrega una identidad digital a una persona.
     */
    IdentidadDigitalResponse agregarIdentidadDigital(IdentidadDigitalRequest request);

    /**
     * Obtiene las identidades digitales de una persona.
     */
    List<IdentidadDigitalResponse> obtenerIdentidadesDigitales(Long personaId);

    /**
     * Elimina una identidad digital.
     */
    void eliminarIdentidadDigital(Long identidadId);

    /**
     * Cuenta el total de personas registradas.
     */
    long contarTotal();

    /**
     * Cuenta personas por nivel de riesgo.
     */
    long contarPorNivelRiesgo(String nivelRiesgo);
}
