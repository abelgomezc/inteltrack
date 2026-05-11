package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Fuente de búsqueda interna para personas.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FuentePersonasInterna implements FuenteBusqueda {

    private final PersonaRepository personaRepository;

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.PERSONAS_INTERNA;
    }

    @Override
    public String getNombre() {
        return "Base de Datos de Personas";
    }

    @Override
    public String getDescripcion() {
        return "Búsqueda en la base de datos interna de personas investigadas";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(
                TipoBusqueda.PERSONA,
                TipoBusqueda.DOCUMENTO,
                TipoBusqueda.CORREO,
                TipoBusqueda.TELEFONO,
                TipoBusqueda.GENERAL
        );
    }

    @Override
    public boolean estaDisponible() {
        return true;
    }

    @Override
    public boolean esFuenteExterna() {
        return false;
    }

    @Override
    public int getPrioridad() {
        return 1; // Alta prioridad para fuentes internas
    }

    @Override
    public List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite) {
        log.info("Buscando personas con término: '{}', tipo: {}", termino, tipoBusqueda);

        List<Persona> personas = personaRepository
                .buscarPorTermino(termino, PageRequest.of(0, limite))
                .getContent();

        return personas.stream()
                .map(this::convertirAResultado)
                .collect(Collectors.toList());
    }

    private ResultadoBusqueda convertirAResultado(Persona persona) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", persona.getId());
        datos.put("nombres", persona.getNombres());
        datos.put("apellidos", persona.getApellidos());
        datos.put("nombreCompleto", persona.getNombreCompleto());
        datos.put("cedula", persona.getCedula());
        datos.put("alias", persona.getAlias());
        datos.put("fechaNacimiento", persona.getFechaNacimiento());
        datos.put("nacionalidad", persona.getNacionalidad());
        datos.put("ciudad", persona.getCiudad());
        datos.put("telefono", persona.getTelefono());
        datos.put("correo", persona.getCorreo());
        datos.put("ocupacion", persona.getOcupacion());
        datos.put("nivelRiesgo", persona.getNivelRiesgo().name());
        datos.put("puntuacionRiesgo", persona.getPuntuacionRiesgo());
        datos.put("tieneAntecedentes", persona.getTieneAntecedentes());
        datos.put("esBuscado", persona.getEsBuscado());
        datos.put("fotoUrl", persona.getFotoUrl());

        Map<String, String> metadatos = new HashMap<>();
        metadatos.put("entidad", "Persona");
        metadatos.put("modulo", "objetivo");

        double relevancia = calcularRelevancia(persona);

        return ResultadoBusqueda.builder()
                .id("persona-" + persona.getId())
                .fuente(TipoFuente.PERSONAS_INTERNA)
                .titulo(persona.getNombreCompleto())
                .descripcion(construirDescripcion(persona))
                .tipo("persona")
                .relevancia(relevancia)
                .datos(datos)
                .urlReferencia("/personas/" + persona.getId())
                .fechaEncontrado(LocalDateTime.now())
                .esCoincidenciaExacta(relevancia > 0.9)
                .metadatos(metadatos)
                .build();
    }

    private String construirDescripcion(Persona persona) {
        StringBuilder sb = new StringBuilder();
        if (persona.getCedula() != null) {
            sb.append("Cédula: ").append(persona.getCedula()).append(" | ");
        }
        sb.append("Riesgo: ").append(persona.getNivelRiesgo().name());
        if (persona.getEsBuscado()) {
            sb.append(" | ⚠️ BUSCADO");
        }
        if (persona.getTieneAntecedentes()) {
            sb.append(" | Antecedentes");
        }
        if (persona.getCiudad() != null) {
            sb.append(" | ").append(persona.getCiudad());
        }
        return sb.toString();
    }

    private double calcularRelevancia(Persona persona) {
        double base = 0.5;
        if (persona.getEsBuscado()) base += 0.2;
        if (persona.getTieneAntecedentes()) base += 0.1;
        if (persona.getNivelRiesgo().ordinal() >= 2) base += 0.15; // ALTO o CRITICO
        return Math.min(base, 1.0);
    }
}
