package com.inteltrack.objetivo.service;

import com.inteltrack.objetivo.dto.EmpresaRequest;
import com.inteltrack.objetivo.dto.EmpresaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de empresas.
 */
public interface EmpresaService {

    /**
     * Crea una nueva empresa.
     */
    EmpresaResponse crear(EmpresaRequest request);

    /**
     * Actualiza una empresa existente.
     */
    EmpresaResponse actualizar(Long id, EmpresaRequest request);

    /**
     * Obtiene una empresa por su ID.
     */
    EmpresaResponse obtenerPorId(Long id);

    /**
     * Obtiene una empresa por su RUC.
     */
    EmpresaResponse obtenerPorRuc(String ruc);

    /**
     * Lista todas las empresas con paginación.
     */
    Page<EmpresaResponse> listar(Pageable pageable);

    /**
     * Busca empresas por término (razón social, nombre comercial, RUC).
     */
    Page<EmpresaResponse> buscar(String termino, Pageable pageable);

    /**
     * Busca empresas fachada.
     */
    List<EmpresaResponse> buscarEmpresasFachada();

    /**
     * Elimina una empresa.
     */
    void eliminar(Long id);

    /**
     * Cuenta el total de empresas registradas.
     */
    long contarTotal();

    /**
     * Cuenta empresas fachada.
     */
    long contarEmpresasFachada();
}
