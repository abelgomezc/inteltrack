package com.inteltrack.investigacion.service;

import com.inteltrack.investigacion.dto.InvestigacionDTO;
import com.inteltrack.investigacion.dto.InvestigacionDTO.CasoResumenDTO;
import com.inteltrack.investigacion.dto.InvestigacionRequest;
import com.inteltrack.investigacion.entity.Caso;
import com.inteltrack.investigacion.entity.Investigacion;
import com.inteltrack.investigacion.entity.Investigacion.EstadoInvestigacion;
import com.inteltrack.investigacion.entity.Investigacion.PrioridadInvestigacion;
import com.inteltrack.investigacion.repository.CasoRepository;
import com.inteltrack.investigacion.repository.InvestigacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvestigacionService {

    private final InvestigacionRepository investigacionRepository;
    private final CasoRepository casoRepository;

    public Page<InvestigacionDTO> listarInvestigaciones(Pageable pageable) {
        return investigacionRepository.findAll(pageable).map(this::toDTO);
    }

    public Page<InvestigacionDTO> listarConFiltros(
            EstadoInvestigacion estado,
            PrioridadInvestigacion prioridad,
            Pageable pageable) {
        return investigacionRepository.findByFiltros(estado, prioridad, pageable).map(this::toDTO);
    }

    public InvestigacionDTO obtenerPorId(Long id) {
        Investigacion inv = investigacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Investigacion no encontrada con ID: " + id));
        return toDTO(inv);
    }

    public InvestigacionDTO obtenerPorCodigo(String codigo) {
        Investigacion inv = investigacionRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RuntimeException("Investigacion no encontrada: " + codigo));
        return toDTO(inv);
    }

    public InvestigacionDTO crearInvestigacion(InvestigacionRequest request, String usuarioCreador) {
        Investigacion inv = Investigacion.builder()
                .codigo(generarCodigo())
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .idCasoRelacionado(request.getCasoId())
                .liderInvestigacion(request.getLiderInvestigacion())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoInvestigacion.ABIERTA)
                .prioridad(request.getPrioridad() != null ? request.getPrioridad() : PrioridadInvestigacion.MEDIO)
                .fechaInicio(request.getFechaInicio() != null ? request.getFechaInicio() : LocalDateTime.now())
                .fechaEstimadaCierre(request.getFechaEstimadaCierre())
                .hipotesis(request.getHipotesis())
                .conclusiones(request.getConclusiones())
                .observaciones(request.getObservaciones())
                .creadoPor(usuarioCreador)
                .build();

        inv = investigacionRepository.save(inv);
        log.info("Investigacion creada: {} - {}", inv.getCodigo(), inv.getTitulo());
        return toDTO(inv);
    }

    public InvestigacionDTO actualizarInvestigacion(Long id, InvestigacionRequest request) {
        Investigacion inv = investigacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Investigacion no encontrada con ID: " + id));

        if (request.getTitulo() != null) inv.setTitulo(request.getTitulo());
        if (request.getDescripcion() != null) inv.setDescripcion(request.getDescripcion());
        if (request.getLiderInvestigacion() != null) inv.setLiderInvestigacion(request.getLiderInvestigacion());
        if (request.getEstado() != null) inv.setEstado(request.getEstado());
        if (request.getPrioridad() != null) inv.setPrioridad(request.getPrioridad());
        if (request.getFechaInicio() != null) inv.setFechaInicio(request.getFechaInicio());
        if (request.getFechaEstimadaCierre() != null) inv.setFechaEstimadaCierre(request.getFechaEstimadaCierre());
        if (request.getHipotesis() != null) inv.setHipotesis(request.getHipotesis());
        if (request.getConclusiones() != null) inv.setConclusiones(request.getConclusiones());
        if (request.getObservaciones() != null) inv.setObservaciones(request.getObservaciones());
        if (request.getCasoId() != null) inv.setIdCasoRelacionado(request.getCasoId());

        if (request.getEstado() == EstadoInvestigacion.CERRADA ||
            request.getEstado() == EstadoInvestigacion.ARCHIVADA) {
            inv.setFechaCierre(LocalDateTime.now());
        }

        inv = investigacionRepository.save(inv);
        log.info("Investigacion actualizada: {}", inv.getCodigo());
        return toDTO(inv);
    }

    public void eliminarInvestigacion(Long id) {
        if (!investigacionRepository.existsById(id)) {
            throw new RuntimeException("Investigacion no encontrada con ID: " + id);
        }
        investigacionRepository.deleteById(id);
        log.info("Investigacion eliminada: {}", id);
    }

    public Page<InvestigacionDTO> buscar(String termino, Pageable pageable) {
        return investigacionRepository.buscarPorTermino(termino, pageable).map(this::toDTO);
    }

    public List<InvestigacionDTO> listarInvestigacionesActivas() {
        return investigacionRepository.findInvestigacionesActivas().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InvestigacionDTO> listarInvestigacionesPrioritarias() {
        return investigacionRepository.findInvestigacionesPrioritarias().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<InvestigacionDTO> listarPorCaso(Long casoId) {
        return investigacionRepository.findByCasoId(casoId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Page<InvestigacionDTO> listarPorEstado(EstadoInvestigacion estado, Pageable pageable) {
        return investigacionRepository.findByEstado(estado, pageable).map(this::toDTO);
    }

    public InvestigacionDTO cambiarEstado(Long id, EstadoInvestigacion nuevoEstado) {
        Investigacion inv = investigacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Investigacion no encontrada con ID: " + id));

        inv.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoInvestigacion.CERRADA || nuevoEstado == EstadoInvestigacion.ARCHIVADA) {
            inv.setFechaCierre(LocalDateTime.now());
        }

        inv = investigacionRepository.save(inv);
        log.info("Estado de investigacion {} cambiado a {}", inv.getCodigo(), nuevoEstado);
        return toDTO(inv);
    }

    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalInvestigaciones", investigacionRepository.count());
        stats.put("investigacionesActivas", investigacionRepository.contarInvestigacionesActivas());

        Map<String, Long> porEstado = new HashMap<>();
        investigacionRepository.contarPorEstado().forEach(row ->
            porEstado.put(row[0].toString(), (Long) row[1])
        );
        stats.put("porEstado", porEstado);

        Map<String, Long> porPrioridad = new HashMap<>();
        investigacionRepository.contarPorPrioridad().forEach(row ->
            porPrioridad.put(row[0].toString(), (Long) row[1])
        );
        stats.put("porPrioridad", porPrioridad);

        return stats;
    }

    private String generarCodigo() {
        String anio = String.valueOf(Year.now().getValue());
        long count = investigacionRepository.count() + 1;
        return String.format("EXP-%s-%05d", anio, count);
    }

    private InvestigacionDTO toDTO(Investigacion inv) {
        return InvestigacionDTO.builder()
                .id(inv.getId())
                .codigo(inv.getCodigo())
                .titulo(inv.getTitulo())
                .descripcion(inv.getDescripcion())
                .caso(null) // Se omite caso para simplificar
                .liderInvestigacion(inv.getLiderInvestigacion())
                .estado(inv.getEstado())
                .prioridad(inv.getPrioridad())
                .fechaInicio(inv.getFechaInicio())
                .fechaEstimadaCierre(inv.getFechaEstimadaCierre())
                .fechaCierre(inv.getFechaCierre())
                .hipotesis(inv.getHipotesis())
                .conclusiones(inv.getConclusiones())
                .observaciones(inv.getObservaciones())
                .fechaCreacion(inv.getFechaCreacion())
                .fechaActualizacion(inv.getFechaActualizacion())
                .creadoPor(inv.getCreadoPor())
                .build();
    }
}
