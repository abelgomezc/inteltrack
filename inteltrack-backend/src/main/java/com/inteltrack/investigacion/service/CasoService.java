package com.inteltrack.investigacion.service;

import com.inteltrack.investigacion.dto.CasoDTO;
import com.inteltrack.investigacion.dto.CasoRequest;
import com.inteltrack.investigacion.entity.Caso;
import com.inteltrack.investigacion.entity.Caso.EstadoCaso;
import com.inteltrack.investigacion.entity.Caso.PrioridadCaso;
import com.inteltrack.investigacion.repository.CasoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CasoService {

    private final CasoRepository casoRepository;

    public Page<CasoDTO> listarCasos(Pageable pageable) {
        return casoRepository.findAll(pageable).map(this::toDTO);
    }

    public CasoDTO obtenerPorId(Long id) {
        Caso caso = casoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caso no encontrado con ID: " + id));
        return toDTO(caso);
    }

    public CasoDTO obtenerPorNumero(String numeroCaso) {
        Caso caso = casoRepository.findByNumeroCaso(numeroCaso)
                .orElseThrow(() -> new RuntimeException("Caso no encontrado: " + numeroCaso));
        return toDTO(caso);
    }

    public CasoDTO crearCaso(CasoRequest request, String usuarioCreador) {
        Caso caso = Caso.builder()
                .numeroCaso(generarNumeroCaso())
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .tipoDelito(request.getTipoDelito())
                .categoria(request.getCategoria())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoCaso.ABIERTO)
                .nivelPrioridad(request.getNivelPrioridad() != null ? request.getNivelPrioridad() : PrioridadCaso.NORMAL)
                .fechaInicio(request.getFechaInicio() != null ? request.getFechaInicio() : LocalDate.now())
                .ciudad(request.getCiudad())
                .pais(request.getPais() != null ? request.getPais() : "Ecuador")
                .fiscalAsignado(request.getFiscalAsignado())
                .notas(request.getNotas())
                .build();

        caso = casoRepository.save(caso);
        log.info("Caso creado: {} - {}", caso.getNumeroCaso(), caso.getTitulo());
        return toDTO(caso);
    }

    public CasoDTO actualizarCaso(Long id, CasoRequest request) {
        Caso caso = casoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caso no encontrado con ID: " + id));

        if (request.getTitulo() != null) caso.setTitulo(request.getTitulo());
        if (request.getDescripcion() != null) caso.setDescripcion(request.getDescripcion());
        if (request.getTipoDelito() != null) caso.setTipoDelito(request.getTipoDelito());
        if (request.getCategoria() != null) caso.setCategoria(request.getCategoria());
        if (request.getEstado() != null) caso.setEstado(request.getEstado());
        if (request.getNivelPrioridad() != null) caso.setNivelPrioridad(request.getNivelPrioridad());
        if (request.getFechaInicio() != null) caso.setFechaInicio(request.getFechaInicio());
        if (request.getCiudad() != null) caso.setCiudad(request.getCiudad());
        if (request.getPais() != null) caso.setPais(request.getPais());
        if (request.getFiscalAsignado() != null) caso.setFiscalAsignado(request.getFiscalAsignado());
        if (request.getNotas() != null) caso.setNotas(request.getNotas());

        // Si se cierra el caso, establecer fecha de cierre
        if (request.getEstado() == EstadoCaso.CERRADO || request.getEstado() == EstadoCaso.ARCHIVADO) {
            caso.setFechaCierre(LocalDate.now());
        }

        caso = casoRepository.save(caso);
        log.info("Caso actualizado: {}", caso.getNumeroCaso());
        return toDTO(caso);
    }

    public void eliminarCaso(Long id) {
        if (!casoRepository.existsById(id)) {
            throw new RuntimeException("Caso no encontrado con ID: " + id);
        }
        casoRepository.deleteById(id);
        log.info("Caso eliminado: {}", id);
    }

    public Page<CasoDTO> buscar(String termino, Pageable pageable) {
        return casoRepository.buscarPorTermino(termino, pageable).map(this::toDTO);
    }

    public List<CasoDTO> listarCasosActivos() {
        return casoRepository.findCasosActivos().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<CasoDTO> listarCasosPrioritarios() {
        return casoRepository.findCasosPrioritarios().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Page<CasoDTO> listarPorEstado(EstadoCaso estado, Pageable pageable) {
        return casoRepository.findByEstado(estado, pageable).map(this::toDTO);
    }

    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalCasos", casoRepository.count());
        stats.put("casosActivos", casoRepository.contarCasosActivos());

        // Contar por estado
        Map<String, Long> porEstado = new HashMap<>();
        casoRepository.contarPorEstado().forEach(row ->
            porEstado.put(row[0].toString(), (Long) row[1])
        );
        stats.put("porEstado", porEstado);

        // Contar por prioridad
        Map<String, Long> porPrioridad = new HashMap<>();
        casoRepository.contarPorPrioridad().forEach(row ->
            porPrioridad.put(row[0].toString(), (Long) row[1])
        );
        stats.put("porPrioridad", porPrioridad);

        // Contar por tipo de delito
        Map<String, Long> porTipoDelito = new HashMap<>();
        casoRepository.contarPorTipoDelito().forEach(row ->
            porTipoDelito.put(row[0].toString(), (Long) row[1])
        );
        stats.put("porTipoDelito", porTipoDelito);

        return stats;
    }

    public CasoDTO cambiarEstado(Long id, EstadoCaso nuevoEstado) {
        Caso caso = casoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caso no encontrado con ID: " + id));

        caso.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoCaso.CERRADO || nuevoEstado == EstadoCaso.ARCHIVADO) {
            caso.setFechaCierre(LocalDate.now());
        }

        caso = casoRepository.save(caso);
        log.info("Estado del caso {} cambiado a {}", caso.getNumeroCaso(), nuevoEstado);
        return toDTO(caso);
    }

    private String generarNumeroCaso() {
        String anio = String.valueOf(Year.now().getValue());
        long count = casoRepository.count() + 1;
        return String.format("CASO-%s-%05d", anio, count);
    }

    private CasoDTO toDTO(Caso caso) {
        return CasoDTO.builder()
                .id(caso.getId())
                .numeroCaso(caso.getNumeroCaso())
                .titulo(caso.getTitulo())
                .descripcion(caso.getDescripcion())
                .tipoDelito(caso.getTipoDelito())
                .categoria(caso.getCategoria())
                .estado(caso.getEstado())
                .nivelPrioridad(caso.getNivelPrioridad())
                .fechaInicio(caso.getFechaInicio())
                .fechaCierre(caso.getFechaCierre())
                .ciudad(caso.getCiudad())
                .pais(caso.getPais())
                .fiscalAsignado(caso.getFiscalAsignado())
                .notas(caso.getNotas())
                .fechaCreacion(caso.getFechaCreacion())
                .fechaActualizacion(caso.getFechaActualizacion())
                .build();
    }
}
