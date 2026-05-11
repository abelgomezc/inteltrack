package com.inteltrack.biometria.service.impl;

import com.inteltrack.biometria.dto.ComparacionAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnRequest;
import com.inteltrack.biometria.dto.PerfilAdnResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.repository.PerfilAdnRepository;
import com.inteltrack.biometria.service.PerfilAdnService;
import com.inteltrack.config.exception.BiometriaException;
import com.inteltrack.investigacion.entity.Caso;
import com.inteltrack.investigacion.repository.CasoRepository;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de perfiles de ADN.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PerfilAdnServiceImpl implements PerfilAdnService {

    private final PerfilAdnRepository adnRepository;
    private final PersonaRepository personaRepository;
    private final CasoRepository casoRepository;

    @Override
    public PerfilAdnResponse crear(PerfilAdnRequest request) {
        log.info("Creando nuevo perfil de ADN con código: {}", request.codigoAdn());

        // Generar código único si no se proporciona
        String codigoAdn = request.codigoAdn();
        if (codigoAdn == null || codigoAdn.isBlank()) {
            codigoAdn = "ADN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        if (adnRepository.existsByCodigoAdn(codigoAdn)) {
            throw new BiometriaException("Ya existe un perfil con el código: " + codigoAdn);
        }

        Persona persona = null;
        if (request.idPersona() != null) {
            persona = personaRepository.findById(request.idPersona())
                    .orElseThrow(() -> new BiometriaException("Persona no encontrada con ID: " + request.idPersona()));
        }

        Caso caso = null;
        if (request.casoOrigenId() != null) {
            caso = casoRepository.findById(request.casoOrigenId())
                    .orElseThrow(() -> new BiometriaException("Caso no encontrado con ID: " + request.casoOrigenId()));
        }

        PerfilAdn perfil = PerfilAdn.builder()
                .codigoAdn(codigoAdn)
                .persona(persona)
                .tipoMuestra(request.tipoMuestra())
                .locusD3s1358(request.locusD3s1358())
                .locusVwa(request.locusVwa())
                .locusFga(request.locusFga())
                .locusD8s1179(request.locusD8s1179())
                .locusD21s11(request.locusD21s11())
                .locusD18s51(request.locusD18s51())
                .locusD5s818(request.locusD5s818())
                .locusD13s317(request.locusD13s317())
                .locusD7s820(request.locusD7s820())
                .locusD16s539(request.locusD16s539())
                .locusTh01(request.locusTh01())
                .locusTpox(request.locusTpox())
                .locusCsf1po(request.locusCsf1po())
                .locusAmelogenina(request.locusAmelogenina())
                .origen(request.origen())
                .laboratorio(request.laboratorio())
                .analista(request.analista())
                .casoOrigen(caso)
                .fechaAnalisis(request.fechaAnalisis())
                .build();

        perfil = adnRepository.save(perfil);
        log.info("Perfil de ADN creado con ID: {}", perfil.getId());

        return PerfilAdnResponse.fromEntity(perfil);
    }

    @Override
    public PerfilAdnResponse actualizar(Long id, PerfilAdnRequest request) {
        log.info("Actualizando perfil de ADN con ID: {}", id);

        PerfilAdn perfil = adnRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con ID: " + id));

        // Verificar código duplicado si cambió
        if (request.codigoAdn() != null && !request.codigoAdn().equals(perfil.getCodigoAdn())) {
            if (adnRepository.existsByCodigoAdn(request.codigoAdn())) {
                throw new BiometriaException("Ya existe un perfil con el código: " + request.codigoAdn());
            }
            perfil.setCodigoAdn(request.codigoAdn());
        }

        Persona persona = null;
        if (request.idPersona() != null) {
            persona = personaRepository.findById(request.idPersona())
                    .orElseThrow(() -> new BiometriaException("Persona no encontrada con ID: " + request.idPersona()));
        }

        Caso caso = null;
        if (request.casoOrigenId() != null) {
            caso = casoRepository.findById(request.casoOrigenId())
                    .orElseThrow(() -> new BiometriaException("Caso no encontrado con ID: " + request.casoOrigenId()));
        }

        perfil.setPersona(persona);
        perfil.setTipoMuestra(request.tipoMuestra());
        perfil.setLocusD3s1358(request.locusD3s1358());
        perfil.setLocusVwa(request.locusVwa());
        perfil.setLocusFga(request.locusFga());
        perfil.setLocusD8s1179(request.locusD8s1179());
        perfil.setLocusD21s11(request.locusD21s11());
        perfil.setLocusD18s51(request.locusD18s51());
        perfil.setLocusD5s818(request.locusD5s818());
        perfil.setLocusD13s317(request.locusD13s317());
        perfil.setLocusD7s820(request.locusD7s820());
        perfil.setLocusD16s539(request.locusD16s539());
        perfil.setLocusTh01(request.locusTh01());
        perfil.setLocusTpox(request.locusTpox());
        perfil.setLocusCsf1po(request.locusCsf1po());
        perfil.setLocusAmelogenina(request.locusAmelogenina());
        perfil.setOrigen(request.origen());
        perfil.setLaboratorio(request.laboratorio());
        perfil.setAnalista(request.analista());
        perfil.setCasoOrigen(caso);
        perfil.setFechaAnalisis(request.fechaAnalisis());

        perfil = adnRepository.save(perfil);
        log.info("Perfil de ADN actualizado: {}", perfil.getId());

        return PerfilAdnResponse.fromEntity(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilAdnResponse obtenerPorId(Long id) {
        log.debug("Obteniendo perfil de ADN con ID: {}", id);

        PerfilAdn perfil = adnRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con ID: " + id));

        return PerfilAdnResponse.fromEntity(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilAdnResponse obtenerPorCodigoAdn(String codigoAdn) {
        log.debug("Obteniendo perfil de ADN con código: {}", codigoAdn);

        PerfilAdn perfil = adnRepository.findByCodigoAdn(codigoAdn)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con código: " + codigoAdn));

        return PerfilAdnResponse.fromEntity(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilAdnResponse> listar(Pageable pageable) {
        log.debug("Listando perfiles de ADN");
        return adnRepository.findAll(pageable)
                .map(PerfilAdnResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PerfilAdnResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando perfiles de ADN con término: {}", termino);
        return adnRepository.buscarPorTermino(termino, pageable)
                .map(PerfilAdnResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilAdnResponse> obtenerPorPersona(Long personaId) {
        log.debug("Obteniendo perfiles de ADN de persona ID: {}", personaId);
        return adnRepository.findByPersonaId(personaId)
                .stream()
                .map(PerfilAdnResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilAdnResponse> obtenerPorCaso(Long casoId) {
        log.debug("Obteniendo perfiles de ADN del caso ID: {}", casoId);
        return adnRepository.findByCasoOrigenId(casoId)
                .stream()
                .map(PerfilAdnResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilAdnResponse> obtenerMuestrasNoIdentificadas() {
        log.debug("Obteniendo muestras no identificadas");
        return adnRepository.findMuestrasNoIdentificadas()
                .stream()
                .map(PerfilAdnResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando perfil de ADN con ID: {}", id);

        if (!adnRepository.existsById(id)) {
            throw new BiometriaException("Perfil de ADN no encontrado con ID: " + id);
        }

        adnRepository.deleteById(id);
        log.info("Perfil de ADN eliminado: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResultadoComparacion> compararAdn(ComparacionAdnRequest request) {
        log.info("Comparando ADN por loci STR individuales");
        long inicio = System.currentTimeMillis();

        List<Object[]> resultados = adnRepository.compararAdn(
                request.d3s1358(),
                request.vwa(),
                request.fga(),
                request.d8s1179(),
                request.d21s11(),
                request.d18s51(),
                request.d5s818(),
                request.d13s317(),
                request.d7s820(),
                request.amelogenina()
        );

        long tiempoProceso = System.currentTimeMillis() - inicio;

        return resultados.stream()
                .map(row -> ResultadoComparacion.builder()
                        .idMuestra(((Number) row[0]).longValue())
                        .codigoMuestra((String) row[1])
                        .idPersona(row[2] != null ? ((Number) row[2]).longValue() : null)
                        .nombrePersona((String) row[3])
                        .lociCoincidentes(((Number) row[4]).intValue())
                        .totalLoci(((Number) row[5]).intValue())
                        .porcentajeCoincidencia(new BigDecimal(row[6].toString()))
                        .nivelCoincidencia((String) row[7])
                        .esCoincidencia(true)
                        .algoritmo("STR-Loci-Comparison")
                        .tiempoProcesoMs((int) tiempoProceso)
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public PerfilAdnResponse asignarAPersona(Long perfilId, Long personaId) {
        log.info("Asignando perfil de ADN {} a persona {}", perfilId, personaId);

        PerfilAdn perfil = adnRepository.findById(perfilId)
                .orElseThrow(() -> new BiometriaException("Perfil de ADN no encontrado con ID: " + perfilId));

        Persona persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new BiometriaException("Persona no encontrada con ID: " + personaId));

        perfil.setPersona(persona);
        perfil = adnRepository.save(perfil);

        log.info("Perfil de ADN {} asignado a persona {}", perfilId, personaId);
        return PerfilAdnResponse.fromEntity(perfil);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return adnRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarMuestrasNoIdentificadas() {
        return adnRepository.countMuestrasNoIdentificadas();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPorPersona(Long personaId) {
        return adnRepository.countByPersonaId(personaId);
    }
}
