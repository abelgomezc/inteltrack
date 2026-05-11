package com.inteltrack.objetivo.service.impl;

import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.repository.PerfilAdnRepository;
import com.inteltrack.config.exception.ObjetivoNotFoundException;
import com.inteltrack.objetivo.dto.*;
import com.inteltrack.objetivo.entity.AliasPersona;
import com.inteltrack.objetivo.entity.IdentidadDigital;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.repository.AliasPersonaRepository;
import com.inteltrack.objetivo.repository.IdentidadDigitalRepository;
import com.inteltrack.objetivo.repository.PersonaRepository;
import com.inteltrack.objetivo.service.PersonaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de personas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final AliasPersonaRepository aliasRepository;
    private final IdentidadDigitalRepository identidadDigitalRepository;
    private final PerfilAdnRepository perfilAdnRepository;

    @Override
    public PersonaResponse crear(PersonaRequest request) {
        log.info("Creando nueva persona con cédula: {}", request.cedula());

        // Verificar si ya existe una persona con la misma cédula
        if (request.cedula() != null && personaRepository.existsByCedula(request.cedula())) {
            throw new ObjetivoNotFoundException("Ya existe una persona con la cédula: " + request.cedula());
        }

        Persona persona = Persona.builder()
                .nombres(request.nombres())
                .apellidos(request.apellidos())
                .alias(request.alias())
                .cedula(request.cedula())
                .pasaporte(request.pasaporte())
                .fechaNacimiento(request.fechaNacimiento())
                .nacionalidad(request.nacionalidad() != null ? request.nacionalidad() : "Ecuatoriana")
                .genero(request.genero())
                .direccion(request.direccion())
                .ciudad(request.ciudad())
                .pais(request.pais() != null ? request.pais() : "Ecuador")
                .telefono(request.telefono())
                .correo(request.correo())
                .ocupacion(request.ocupacion())
                .nivelRiesgo(request.nivelRiesgo() != null ? request.nivelRiesgo() : NivelRiesgo.BAJO)
                .tieneAntecedentes(request.tieneAntecedentes() != null ? request.tieneAntecedentes() : false)
                .esBuscado(request.esBuscado() != null ? request.esBuscado() : false)
                .fotoUrl(request.fotoUrl())
                .notas(request.notas())
                .build();

        persona = personaRepository.save(persona);
        log.info("Persona creada con ID: {}", persona.getId());

        // Procesar secuencia ADN si se proporcionó
        if (request.secuenciaAdn() != null && !request.secuenciaAdn().isBlank()) {
            procesarSecuenciaAdn(persona, request.secuenciaAdn());
        }

        return PersonaResponse.fromEntity(persona);
    }

    @Override
    public PersonaResponse actualizar(Long id, PersonaRequest request) {
        log.info("Actualizando persona con ID: {}", id);

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Persona no encontrada con ID: " + id));

        // Verificar cédula duplicada si cambió
        if (request.cedula() != null && !request.cedula().equals(persona.getCedula())) {
            if (personaRepository.existsByCedula(request.cedula())) {
                throw new ObjetivoNotFoundException("Ya existe una persona con la cédula: " + request.cedula());
            }
        }

        persona.setNombres(request.nombres());
        persona.setApellidos(request.apellidos());
        persona.setAlias(request.alias());
        persona.setCedula(request.cedula());
        persona.setPasaporte(request.pasaporte());
        persona.setFechaNacimiento(request.fechaNacimiento());
        persona.setNacionalidad(request.nacionalidad() != null ? request.nacionalidad() : persona.getNacionalidad());
        persona.setGenero(request.genero());
        persona.setDireccion(request.direccion());
        persona.setCiudad(request.ciudad());
        persona.setPais(request.pais() != null ? request.pais() : persona.getPais());
        persona.setTelefono(request.telefono());
        persona.setCorreo(request.correo());
        persona.setOcupacion(request.ocupacion());
        persona.setNivelRiesgo(request.nivelRiesgo() != null ? request.nivelRiesgo() : persona.getNivelRiesgo());
        persona.setTieneAntecedentes(request.tieneAntecedentes() != null ? request.tieneAntecedentes() : persona.getTieneAntecedentes());
        persona.setEsBuscado(request.esBuscado() != null ? request.esBuscado() : persona.getEsBuscado());
        persona.setFotoUrl(request.fotoUrl());
        persona.setNotas(request.notas());

        persona = personaRepository.save(persona);
        log.info("Persona actualizada: {}", persona.getId());

        // Procesar secuencia ADN si se proporcionó
        if (request.secuenciaAdn() != null && !request.secuenciaAdn().isBlank()) {
            procesarSecuenciaAdn(persona, request.secuenciaAdn());
        }

        return PersonaResponse.fromEntity(persona);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonaResponse obtenerPorId(Long id) {
        log.debug("Obteniendo persona con ID: {}", id);

        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Persona no encontrada con ID: " + id));

        // Obtener perfiles ADN de la persona
        var perfilesAdn = perfilAdnRepository.findByPersonaId(id);

        return PersonaResponse.fromEntityConRelaciones(persona, perfilesAdn);
    }

    @Override
    @Transactional(readOnly = true)
    public PersonaResponse obtenerPorCedula(String cedula) {
        log.debug("Obteniendo persona con cédula: {}", cedula);

        Persona persona = personaRepository.findByCedula(cedula)
                .orElseThrow(() -> new ObjetivoNotFoundException("Persona no encontrada con cédula: " + cedula));

        // Obtener perfiles ADN de la persona
        var perfilesAdn = perfilAdnRepository.findByPersonaId(persona.getId());

        return PersonaResponse.fromEntityConRelaciones(persona, perfilesAdn);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PersonaListResponse> listar(Pageable pageable) {
        log.debug("Listando personas con paginación");
        return personaRepository.findAll(pageable)
                .map(PersonaListResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PersonaListResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando personas con término: {}", termino);
        return personaRepository.buscarPorTermino(termino, pageable)
                .map(PersonaListResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonaListResponse> buscarAvanzado(String termino, Integer limite) {
        log.debug("Búsqueda avanzada de personas con término: {}, límite: {}", termino, limite);
        // Usar la función de BD para búsqueda con relevancia
        List<Object[]> resultados = personaRepository.buscarConRelevancia(termino);

        return resultados.stream()
                .limit(limite != null ? limite : 20)
                .map(row -> {
                    Long personaId = ((Number) row[0]).longValue();
                    return personaRepository.findById(personaId)
                            .map(PersonaListResponse::fromEntity)
                            .orElse(null);
                })
                .filter(p -> p != null)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando persona con ID: {}", id);

        if (!personaRepository.existsById(id)) {
            throw new ObjetivoNotFoundException("Persona no encontrada con ID: " + id);
        }

        personaRepository.deleteById(id);
        log.info("Persona eliminada: {}", id);
    }

    @Override
    public AliasResponse agregarAlias(Long personaId, String alias, String contexto) {
        log.info("Agregando alias '{}' a persona ID: {}", alias, personaId);

        Persona persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new ObjetivoNotFoundException("Persona no encontrada con ID: " + personaId));

        AliasPersona aliasPersona = AliasPersona.builder()
                .persona(persona)
                .alias(alias)
                .contexto(contexto)
                .build();

        aliasPersona = aliasRepository.save(aliasPersona);
        log.info("Alias agregado con ID: {}", aliasPersona.getId());

        return AliasResponse.fromEntity(aliasPersona);
    }

    @Override
    public void eliminarAlias(Long aliasId) {
        log.info("Eliminando alias con ID: {}", aliasId);

        if (!aliasRepository.existsById(aliasId)) {
            throw new ObjetivoNotFoundException("Alias no encontrado con ID: " + aliasId);
        }

        aliasRepository.deleteById(aliasId);
        log.info("Alias eliminado: {}", aliasId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AliasResponse> obtenerAlias(Long personaId) {
        log.debug("Obteniendo alias de persona ID: {}", personaId);

        if (!personaRepository.existsById(personaId)) {
            throw new ObjetivoNotFoundException("Persona no encontrada con ID: " + personaId);
        }

        return aliasRepository.findByPersonaId(personaId)
                .stream()
                .map(AliasResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public IdentidadDigitalResponse agregarIdentidadDigital(IdentidadDigitalRequest request) {
        log.info("Agregando identidad digital a persona ID: {}", request.idPersona());

        Persona persona = personaRepository.findById(request.idPersona())
                .orElseThrow(() -> new ObjetivoNotFoundException("Persona no encontrada con ID: " + request.idPersona()));

        IdentidadDigital identidad = IdentidadDigital.builder()
                .persona(persona)
                .plataforma(request.plataforma())
                .nombreUsuario(request.nombreUsuario())
                .urlPerfil(request.urlPerfil())
                .correoAsociado(request.correoAsociado())
                .esVerificado(request.esVerificado() != null ? request.esVerificado() : false)
                .estaActivo(request.estaActivo() != null ? request.estaActivo() : true)
                .build();

        identidad = identidadDigitalRepository.save(identidad);
        log.info("Identidad digital agregada con ID: {}", identidad.getId());

        return IdentidadDigitalResponse.fromEntity(identidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IdentidadDigitalResponse> obtenerIdentidadesDigitales(Long personaId) {
        log.debug("Obteniendo identidades digitales de persona ID: {}", personaId);

        if (!personaRepository.existsById(personaId)) {
            throw new ObjetivoNotFoundException("Persona no encontrada con ID: " + personaId);
        }

        return identidadDigitalRepository.findByPersonaId(personaId)
                .stream()
                .map(IdentidadDigitalResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminarIdentidadDigital(Long identidadId) {
        log.info("Eliminando identidad digital con ID: {}", identidadId);

        if (!identidadDigitalRepository.existsById(identidadId)) {
            throw new ObjetivoNotFoundException("Identidad digital no encontrada con ID: " + identidadId);
        }

        identidadDigitalRepository.deleteById(identidadId);
        log.info("Identidad digital eliminada: {}", identidadId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return personaRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPorNivelRiesgo(String nivelRiesgo) {
        try {
            NivelRiesgo nivel = NivelRiesgo.valueOf(nivelRiesgo.toUpperCase());
            return personaRepository.contarPorNivelRiesgo(nivel);
        } catch (IllegalArgumentException e) {
            log.warn("Nivel de riesgo inválido: {}", nivelRiesgo);
            return 0;
        }
    }

    // ==================== Métodos Privados ====================

    /**
     * Procesa una secuencia STR y crea un perfil ADN para la persona.
     * Formatos soportados:
     * - D3S1358:14,16; vWA:18,20; ...
     * - D3S1358=14,16 | vWA=18,20 | ...
     */
    private void procesarSecuenciaAdn(Persona persona, String secuenciaAdn) {
        log.info("Procesando secuencia ADN para persona ID: {}", persona.getId());

        Map<String, String> loci = parsearSecuenciaStr(secuenciaAdn);

        if (loci.isEmpty()) {
            log.warn("No se pudieron extraer loci de la secuencia ADN proporcionada");
            return;
        }

        // Generar código único para la muestra
        String codigoAdn = "ADN-" + persona.getId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        PerfilAdn perfil = PerfilAdn.builder()
                .persona(persona)
                .codigoAdn(codigoAdn)
                .tipoMuestra(PerfilAdn.TipoMuestra.OTRO)
                .locusD3s1358(loci.get("d3s1358"))
                .locusVwa(loci.get("vwa"))
                .locusFga(loci.get("fga"))
                .locusD8s1179(loci.get("d8s1179"))
                .locusD21s11(loci.get("d21s11"))
                .locusD18s51(loci.get("d18s51"))
                .locusD5s818(loci.get("d5s818"))
                .locusD13s317(loci.get("d13s317"))
                .locusD7s820(loci.get("d7s820"))
                .locusD16s539(loci.get("d16s539"))
                .locusTh01(loci.get("th01"))
                .locusTpox(loci.get("tpox"))
                .locusCsf1po(loci.get("csf1po"))
                .locusAmelogenina(loci.get("amel"))
                .fechaAnalisis(java.time.LocalDate.now())
                .origen("Formulario de persona")
                .build();

        perfilAdnRepository.save(perfil);
        log.info("Perfil ADN creado con código: {} para persona ID: {}", codigoAdn, persona.getId());
    }

    /**
     * Parsea una cadena STR y extrae los valores de cada locus.
     * Soporta múltiples formatos y alias de nombres de loci.
     */
    private Map<String, String> parsearSecuenciaStr(String secuencia) {
        Map<String, String> resultado = new HashMap<>();

        // Mapeo de alias a nombres normalizados
        Map<String, String> aliasLoci = new HashMap<>();
        aliasLoci.put("d3s1358", "d3s1358");
        aliasLoci.put("d3", "d3s1358");
        aliasLoci.put("vwa", "vwa");
        aliasLoci.put("d16s539", "d16s539");
        aliasLoci.put("d16", "d16s539");
        aliasLoci.put("csf1po", "csf1po");
        aliasLoci.put("csf", "csf1po");
        aliasLoci.put("tpox", "tpox");
        aliasLoci.put("d8s1179", "d8s1179");
        aliasLoci.put("d8", "d8s1179");
        aliasLoci.put("d21s11", "d21s11");
        aliasLoci.put("d21", "d21s11");
        aliasLoci.put("d18s51", "d18s51");
        aliasLoci.put("d18", "d18s51");
        aliasLoci.put("d2s441", "d2s441");
        aliasLoci.put("d19s433", "d19s433");
        aliasLoci.put("th01", "th01");
        aliasLoci.put("fga", "fga");
        aliasLoci.put("d22s1045", "d22s1045");
        aliasLoci.put("d5s818", "d5s818");
        aliasLoci.put("d5", "d5s818");
        aliasLoci.put("d13s317", "d13s317");
        aliasLoci.put("d13", "d13s317");
        aliasLoci.put("d7s820", "d7s820");
        aliasLoci.put("d7", "d7s820");
        aliasLoci.put("se33", "se33");
        aliasLoci.put("d10s1248", "d10s1248");
        aliasLoci.put("d1s1656", "d1s1656");
        aliasLoci.put("d12s391", "d12s391");
        aliasLoci.put("d2s1338", "d2s1338");
        aliasLoci.put("amel", "amel");
        aliasLoci.put("amelogenina", "amel");

        // Normalizar entrada
        String cleanInput = secuencia.trim().toUpperCase();
        if (cleanInput.isEmpty()) return resultado;

        // Normalizar separadores
        String normalized = cleanInput.replace("|", ";").replace("=", ":");

        // Dividir por separadores comunes
        String[] parts = normalized.split("[;\\t]|\\s{2,}");

        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) continue;

            // Buscar patrón LOCUS:ALELOS o LOCUS ALELOS
            String[] match = part.split("[:：\\s]+", 2);
            if (match.length == 2) {
                String locusName = match[0].toLowerCase().replaceAll("\\s", "");
                String alelos = match[1].trim();

                String normalizedLocus = aliasLoci.get(locusName);
                if (normalizedLocus != null && !alelos.isEmpty()) {
                    resultado.put(normalizedLocus, alelos);
                }
            }
        }

        log.debug("Loci extraídos de secuencia ADN: {}", resultado.keySet());
        return resultado;
    }
}
