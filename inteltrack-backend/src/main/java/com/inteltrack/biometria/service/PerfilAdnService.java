package com.inteltrack.biometria.service;

import com.inteltrack.biometria.dto.ComparacionAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Servicio para gestión de perfiles de ADN.
 */
public interface PerfilAdnService {

    PerfilAdnResponse crear(PerfilAdnRequest request);

    PerfilAdnResponse actualizar(Long id, PerfilAdnRequest request);

    PerfilAdnResponse obtenerPorId(Long id);

    PerfilAdnResponse obtenerPorCodigoAdn(String codigoAdn);

    Page<PerfilAdnResponse> listar(Pageable pageable);

    Page<PerfilAdnResponse> buscar(String termino, Pageable pageable);

    List<PerfilAdnResponse> obtenerPorPersona(Long personaId);

    List<PerfilAdnResponse> obtenerPorCaso(Long casoId);

    List<PerfilAdnResponse> obtenerMuestrasNoIdentificadas();

    void eliminar(Long id);

    /**
     * Compara un perfil de ADN contra la base de datos usando loci STR individuales.
     */
    List<ResultadoComparacion> compararAdn(ComparacionAdnRequest request);

    /**
     * Asigna una muestra a una persona.
     */
    PerfilAdnResponse asignarAPersona(Long perfilId, Long personaId);

    long contarTotal();

    long contarMuestrasNoIdentificadas();

    long contarPorPersona(Long personaId);
}
