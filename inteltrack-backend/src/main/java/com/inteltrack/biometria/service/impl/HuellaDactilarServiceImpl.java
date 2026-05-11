package com.inteltrack.biometria.service.impl;

import com.inteltrack.biometria.dto.HuellaDactilarRequest;
import com.inteltrack.biometria.dto.HuellaDactilarResponse;
import com.inteltrack.biometria.dto.ResultadoComparacion;
import com.inteltrack.biometria.entity.HuellaDactilar;
import com.inteltrack.biometria.entity.HuellaDactilar.CalidadHuella;
import com.inteltrack.biometria.repository.HuellaDactilarRepository;
import com.inteltrack.biometria.service.HuellaDactilarService;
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
 * Implementación del servicio de huellas dactilares.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HuellaDactilarServiceImpl implements HuellaDactilarService {

    private final HuellaDactilarRepository huellaRepository;
    private final PersonaRepository personaRepository;
    private final CasoRepository casoRepository;

    @Override
    public HuellaDactilarResponse crear(HuellaDactilarRequest request) {
        log.info("Creando nueva huella dactilar, dedo: {}", request.dedo());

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

        // Generar código único si no se proporciona
        String codigoHuella = request.codigoHuella();
        if (codigoHuella == null || codigoHuella.isBlank()) {
            codigoHuella = "HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        // Verificar que el código no exista
        if (huellaRepository.existsByCodigoHuella(codigoHuella)) {
            throw new BiometriaException("Ya existe una huella con el código: " + codigoHuella);
        }

        HuellaDactilar huella = HuellaDactilar.builder()
                .codigoHuella(codigoHuella)
                .persona(persona)
                .dedo(request.dedo())
                .hashMinutiae(request.hashMinutiae())
                .plantillaBase64(request.plantillaBase64())
                .calidad(request.calidad() != null ? request.calidad() : CalidadHuella.MEDIA)
                .tipoSensor(request.tipoSensor())
                .origen(request.origen())
                .casoOrigen(caso)
                .fechaRegistro(request.fechaRegistro())
                .registradoPor(request.registradoPor())
                .build();

        huella = huellaRepository.save(huella);
        log.info("Huella dactilar creada con ID: {}", huella.getId());

        return HuellaDactilarResponse.fromEntity(huella);
    }

    @Override
    public HuellaDactilarResponse actualizar(Long id, HuellaDactilarRequest request) {
        log.info("Actualizando huella dactilar con ID: {}", id);

        HuellaDactilar huella = huellaRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Huella dactilar no encontrada con ID: " + id));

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

        // Verificar código único si cambió
        if (request.codigoHuella() != null && !request.codigoHuella().equals(huella.getCodigoHuella())) {
            if (huellaRepository.existsByCodigoHuella(request.codigoHuella())) {
                throw new BiometriaException("Ya existe una huella con el código: " + request.codigoHuella());
            }
            huella.setCodigoHuella(request.codigoHuella());
        }

        huella.setPersona(persona);
        huella.setDedo(request.dedo());
        huella.setHashMinutiae(request.hashMinutiae());
        huella.setPlantillaBase64(request.plantillaBase64());
        huella.setCalidad(request.calidad());
        huella.setTipoSensor(request.tipoSensor());
        huella.setOrigen(request.origen());
        huella.setCasoOrigen(caso);
        huella.setFechaRegistro(request.fechaRegistro());
        huella.setRegistradoPor(request.registradoPor());

        huella = huellaRepository.save(huella);
        log.info("Huella dactilar actualizada: {}", huella.getId());

        return HuellaDactilarResponse.fromEntity(huella);
    }

    @Override
    @Transactional(readOnly = true)
    public HuellaDactilarResponse obtenerPorId(Long id) {
        log.debug("Obteniendo huella dactilar con ID: {}", id);

        HuellaDactilar huella = huellaRepository.findById(id)
                .orElseThrow(() -> new BiometriaException("Huella dactilar no encontrada con ID: " + id));

        return HuellaDactilarResponse.fromEntity(huella);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HuellaDactilarResponse> listar(Pageable pageable) {
        log.debug("Listando huellas dactilares");
        return huellaRepository.findAll(pageable)
                .map(HuellaDactilarResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HuellaDactilarResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando huellas con término: {}", termino);
        return huellaRepository.buscarPorTermino(termino, pageable)
                .map(HuellaDactilarResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HuellaDactilarResponse> obtenerPorPersona(Long personaId) {
        log.debug("Obteniendo huellas de persona ID: {}", personaId);
        return huellaRepository.findByPersonaId(personaId)
                .stream()
                .map(HuellaDactilarResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HuellaDactilarResponse> obtenerPorCaso(Long casoId) {
        log.debug("Obteniendo huellas del caso ID: {}", casoId);
        return huellaRepository.findByCasoOrigenId(casoId)
                .stream()
                .map(HuellaDactilarResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HuellaDactilarResponse> obtenerNoIdentificadas() {
        log.debug("Obteniendo huellas no identificadas");
        return huellaRepository.findHuellasNoIdentificadas()
                .stream()
                .map(HuellaDactilarResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando huella dactilar con ID: {}", id);

        if (!huellaRepository.existsById(id)) {
            throw new BiometriaException("Huella dactilar no encontrada con ID: " + id);
        }

        huellaRepository.deleteById(id);
        log.info("Huella dactilar eliminada: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResultadoComparacion> compararHuella(String hashMinutiae, Double umbral) {
        log.info("Comparando huella con umbral: {}", umbral);
        long inicio = System.currentTimeMillis();

        List<Object[]> resultados = huellaRepository.compararHuella(hashMinutiae, umbral != null ? umbral : 0.85);

        long tiempoProceso = System.currentTimeMillis() - inicio;

        return resultados.stream()
                .map(row -> ResultadoComparacion.builder()
                        .idMuestra(((Number) row[0]).longValue())
                        .idPersona(row[1] != null ? ((Number) row[1]).longValue() : null)
                        .nombrePersona(row[2] != null ? (String) row[2] : null)
                        .cedula(row[3] != null ? (String) row[3] : null)
                        .porcentajeCoincidencia(new BigDecimal(row[4].toString()))
                        .esCoincidencia(true)
                        .algoritmo("Minutiae-Hash-Similarity")
                        .tiempoProcesoMs((int) tiempoProceso)
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public HuellaDactilarResponse asignarAPersona(Long huellaId, Long personaId) {
        log.info("Asignando huella {} a persona {}", huellaId, personaId);

        HuellaDactilar huella = huellaRepository.findById(huellaId)
                .orElseThrow(() -> new BiometriaException("Huella dactilar no encontrada con ID: " + huellaId));

        Persona persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new BiometriaException("Persona no encontrada con ID: " + personaId));

        huella.setPersona(persona);
        huella = huellaRepository.save(huella);

        log.info("Huella {} asignada a persona {}", huellaId, personaId);
        return HuellaDactilarResponse.fromEntity(huella);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return huellaRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarNoIdentificadas() {
        return huellaRepository.countHuellasNoIdentificadas();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPorPersona(Long personaId) {
        return huellaRepository.countByPersonaId(personaId);
    }
}
