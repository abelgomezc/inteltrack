package com.inteltrack.biometria.service;

import com.inteltrack.biometria.dto.HuellaDactilarRequest;
import com.inteltrack.biometria.dto.HuellaDactilarResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de huellas dactilares.
 */
public interface HuellaDactilarService {

    HuellaDactilarResponse crear(HuellaDactilarRequest request);

    HuellaDactilarResponse actualizar(Long id, HuellaDactilarRequest request);

    HuellaDactilarResponse obtenerPorId(Long id);

    Page<HuellaDactilarResponse> listar(Pageable pageable);

    Page<HuellaDactilarResponse> buscar(String termino, Pageable pageable);

    List<HuellaDactilarResponse> obtenerPorPersona(Long personaId);

    List<HuellaDactilarResponse> obtenerPorCaso(Long casoId);

    List<HuellaDactilarResponse> obtenerNoIdentificadas();

    void eliminar(Long id);

    /**
     * Compara una huella contra la base de datos.
     */
    List<ResultadoComparacion> compararHuella(String hashMinutiae, Double umbral);

    /**
     * Asigna una huella a una persona.
     */
    HuellaDactilarResponse asignarAPersona(Long huellaId, Long personaId);

    long contarTotal();

    long contarNoIdentificadas();

    long contarPorPersona(Long personaId);
}
