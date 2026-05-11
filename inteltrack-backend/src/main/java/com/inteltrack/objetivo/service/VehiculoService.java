package com.inteltrack.objetivo.service;

import com.inteltrack.objetivo.dto.VehiculoRequest;
import com.inteltrack.objetivo.dto.VehiculoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de vehículos.
 */
public interface VehiculoService {

    /**
     * Crea un nuevo vehículo.
     */
    VehiculoResponse crear(VehiculoRequest request);

    /**
     * Actualiza un vehículo existente.
     */
    VehiculoResponse actualizar(Long id, VehiculoRequest request);

    /**
     * Obtiene un vehículo por su ID.
     */
    VehiculoResponse obtenerPorId(Long id);

    /**
     * Obtiene un vehículo por su placa.
     */
    VehiculoResponse obtenerPorPlaca(String placa);

    /**
     * Lista todos los vehículos con paginación.
     */
    Page<VehiculoResponse> listar(Pageable pageable);

    /**
     * Busca vehículos por término (placa, marca, modelo).
     */
    Page<VehiculoResponse> buscar(String termino, Pageable pageable);

    /**
     * Busca vehículos robados.
     */
    List<VehiculoResponse> buscarVehiculosRobados();

    /**
     * Obtiene vehículos de una persona.
     */
    List<VehiculoResponse> obtenerPorPropietario(Long propietarioId);

    /**
     * Obtiene vehículos de una empresa.
     */
    List<VehiculoResponse> obtenerPorEmpresa(Long empresaId);

    /**
     * Elimina un vehículo.
     */
    void eliminar(Long id);

    /**
     * Cuenta el total de vehículos registrados.
     */
    long contarTotal();

    /**
     * Cuenta vehículos robados.
     */
    long contarVehiculosRobados();
}
