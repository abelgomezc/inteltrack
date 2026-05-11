package com.inteltrack.grafo.service;

import com.inteltrack.grafo.dto.*;
import com.inteltrack.grafo.entity.RelacionPersona;
import com.inteltrack.grafo.repository.RelacionPersonaRepository;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class GrafoService {

    private final RelacionPersonaRepository relacionRepository;
    private final PersonaRepository personaRepository;

    /**
     * Obtiene el grafo de relaciones de una persona con profundidad especificada.
     */
    public GrafoResponse obtenerGrafoPersona(Long personaId, int profundidad) {
        log.info("Generando grafo para persona {} con profundidad {}", personaId, profundidad);

        Set<Long> personasVisitadas = new HashSet<>();
        Set<Long> relacionesVisitadas = new HashSet<>();
        List<NodoGrafo> nodos = new ArrayList<>();
        List<EnlaceGrafo> enlaces = new ArrayList<>();

        // Agregar nodo central
        Persona personaCentral = personaRepository.findById(personaId)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada: " + personaId));

        nodos.add(crearNodoPersona(personaCentral, true));
        personasVisitadas.add(personaId);

        // Expandir por niveles de profundidad
        Set<Long> personasNivelActual = Set.of(personaId);

        for (int nivel = 0; nivel < profundidad; nivel++) {
            Set<Long> personasSiguienteNivel = new HashSet<>();

            for (Long pid : personasNivelActual) {
                List<RelacionPersona> relaciones = relacionRepository.findByPersonaId(pid);

                for (RelacionPersona rel : relaciones) {
                    // Evitar relaciones duplicadas
                    if (relacionesVisitadas.contains(rel.getId())) continue;
                    relacionesVisitadas.add(rel.getId());

                    // Agregar enlace
                    enlaces.add(crearEnlace(rel));

                    // Agregar persona relacionada si no existe
                    Long otraPersonaId = rel.getIdPersonaA().equals(pid) ? rel.getIdPersonaB() : rel.getIdPersonaA();

                    if (!personasVisitadas.contains(otraPersonaId)) {
                        personaRepository.findById(otraPersonaId).ifPresent(p -> {
                            nodos.add(crearNodoPersona(p, false));
                            personasVisitadas.add(otraPersonaId);
                            personasSiguienteNivel.add(otraPersonaId);
                        });
                    }
                }
            }

            personasNivelActual = personasSiguienteNivel;
            if (personasNivelActual.isEmpty()) break;
        }

        return GrafoResponse.builder()
                .nodos(nodos)
                .enlaces(enlaces)
                .totalNodos(nodos.size())
                .totalEnlaces(enlaces.size())
                .nodoCentral("persona-" + personaId)
                .profundidad(profundidad)
                .build();
    }

    /**
     * Obtiene el grafo completo de relaciones (limitado).
     */
    public GrafoResponse obtenerGrafoCompleto(int limite) {
        log.info("Generando grafo completo con limite {}", limite);

        List<RelacionPersona> relaciones = relacionRepository.findAll()
                .stream()
                .limit(limite)
                .collect(Collectors.toList());

        Set<Long> personaIds = new HashSet<>();
        List<EnlaceGrafo> enlaces = new ArrayList<>();

        for (RelacionPersona rel : relaciones) {
            personaIds.add(rel.getIdPersonaA());
            personaIds.add(rel.getIdPersonaB());
            enlaces.add(crearEnlace(rel));
        }

        List<NodoGrafo> nodos = personaRepository.findAllById(personaIds)
                .stream()
                .map(p -> crearNodoPersona(p, false))
                .collect(Collectors.toList());

        return GrafoResponse.builder()
                .nodos(nodos)
                .enlaces(enlaces)
                .totalNodos(nodos.size())
                .totalEnlaces(enlaces.size())
                .profundidad(1)
                .build();
    }

    /**
     * Crea una nueva relación entre personas.
     */
    @Transactional
    public RelacionPersona crearRelacion(RelacionRequest request) {
        // Verificar que las personas existen
        if (!personaRepository.existsById(request.getIdPersonaA())) {
            throw new RuntimeException("Persona A no encontrada: " + request.getIdPersonaA());
        }
        if (!personaRepository.existsById(request.getIdPersonaB())) {
            throw new RuntimeException("Persona B no encontrada: " + request.getIdPersonaB());
        }

        RelacionPersona relacion = RelacionPersona.builder()
                .idPersonaA(request.getIdPersonaA())
                .idPersonaB(request.getIdPersonaB())
                .tipoRelacion(request.getTipoRelacion())
                .descripcion(request.getDescripcion())
                .nivelConfianza(request.getNivelConfianza() != null ?
                        request.getNivelConfianza() : RelacionPersona.NivelConfianza.PROBABLE)
                .fuente(request.getFuente())
                .bidireccional(request.getBidireccional())
                .build();

        relacion = relacionRepository.save(relacion);
        log.info("Relación creada: {} <-> {} ({})",
                request.getIdPersonaA(), request.getIdPersonaB(), request.getTipoRelacion());
        return relacion;
    }

    /**
     * Elimina una relación.
     */
    @Transactional
    public void eliminarRelacion(Long relacionId) {
        if (!relacionRepository.existsById(relacionId)) {
            throw new RuntimeException("Relación no encontrada: " + relacionId);
        }
        relacionRepository.deleteById(relacionId);
        log.info("Relación eliminada: {}", relacionId);
    }

    /**
     * Obtiene estadísticas del grafo.
     */
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();

        long totalRelaciones = relacionRepository.count();
        long totalPersonas = personaRepository.count();

        stats.put("totalNodos", totalPersonas);
        stats.put("totalRelaciones", totalRelaciones);
        stats.put("promedioConexiones", totalPersonas > 0 ?
                (double) totalRelaciones * 2 / totalPersonas : 0);

        // Contar por tipo de relación
        Map<String, Long> porTipo = new HashMap<>();
        for (RelacionPersona.TipoRelacion tipo : RelacionPersona.TipoRelacion.values()) {
            long count = relacionRepository.findByTipoRelacion(tipo).size();
            if (count > 0) {
                porTipo.put(tipo.name(), count);
            }
        }
        stats.put("porTipoRelacion", porTipo);

        return stats;
    }

    private NodoGrafo crearNodoPersona(Persona persona, boolean esCentral) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("cedula", persona.getCedula());
        datos.put("alias", persona.getAlias());
        datos.put("ocupacion", persona.getOcupacion());
        datos.put("ciudad", persona.getCiudad());
        datos.put("tieneAntecedentes", persona.getTieneAntecedentes());
        datos.put("esBuscado", persona.getEsBuscado());

        return NodoGrafo.builder()
                .id("persona-" + persona.getId())
                .label(persona.getNombreCompleto())
                .tipo("PERSONA")
                .nivelRiesgo(persona.getNivelRiesgo().name())
                .puntuacionRiesgo(persona.getPuntuacionRiesgo())
                .fotoUrl(persona.getFotoUrl())
                .esCentral(esCentral)
                .datos(datos)
                .build();
    }

    private EnlaceGrafo crearEnlace(RelacionPersona relacion) {
        return EnlaceGrafo.builder()
                .id("rel-" + relacion.getId())
                .source("persona-" + relacion.getIdPersonaA())
                .target("persona-" + relacion.getIdPersonaB())
                .tipoRelacion(relacion.getTipoRelacion().name())
                .descripcion(relacion.getDescripcion())
                .nivelConfianza(relacion.getNivelConfianza().name())
                .bidireccional(relacion.getBidireccional())
                .fuente(relacion.getFuente())
                .build();
    }
}
