package com.inteltrack.objetivo.service.impl;

import com.inteltrack.config.exception.ObjetivoNotFoundException;
import com.inteltrack.objetivo.dto.VehiculoRequest;
import com.inteltrack.objetivo.dto.VehiculoResponse;
import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.entity.Vehiculo;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import com.inteltrack.objetivo.repository.PersonaRepository;
import com.inteltrack.objetivo.repository.VehiculoRepository;
import com.inteltrack.objetivo.service.VehiculoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de vehículos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VehiculoServiceImpl implements VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final PersonaRepository personaRepository;
    private final EmpresaRepository empresaRepository;

    @Override
    public VehiculoResponse crear(VehiculoRequest request) {
        log.info("Creando nuevo vehículo con placa: {}", request.placa());

        // Verificar si ya existe un vehículo con la misma placa
        if (vehiculoRepository.existsByPlaca(request.placa())) {
            throw new ObjetivoNotFoundException("Ya existe un vehículo con la placa: " + request.placa());
        }

        Persona propietario = null;
        if (request.idPropietario() != null) {
            propietario = personaRepository.findById(request.idPropietario())
                    .orElseThrow(() -> new ObjetivoNotFoundException("Propietario no encontrado con ID: " + request.idPropietario()));
        }

        Empresa empresa = null;
        if (request.idEmpresa() != null) {
            empresa = empresaRepository.findById(request.idEmpresa())
                    .orElseThrow(() -> new ObjetivoNotFoundException("Empresa no encontrada con ID: " + request.idEmpresa()));
        }

        Vehiculo vehiculo = Vehiculo.builder()
                .placa(request.placa())
                .marca(request.marca())
                .modelo(request.modelo())
                .anio(request.anio())
                .color(request.color())
                .tipo(request.tipo())
                .numeroChasis(request.numeroChasis())
                .numeroMotor(request.numeroMotor())
                .propietario(propietario)
                .empresa(empresa)
                .esRobado(request.esRobado() != null ? request.esRobado() : false)
                .notas(request.notas())
                .build();

        vehiculo = vehiculoRepository.save(vehiculo);
        log.info("Vehículo creado con ID: {}", vehiculo.getId());

        return VehiculoResponse.fromEntity(vehiculo);
    }

    @Override
    public VehiculoResponse actualizar(Long id, VehiculoRequest request) {
        log.info("Actualizando vehículo con ID: {}", id);

        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Vehículo no encontrado con ID: " + id));

        // Verificar placa duplicada si cambió
        if (!request.placa().equals(vehiculo.getPlaca())) {
            if (vehiculoRepository.existsByPlaca(request.placa())) {
                throw new ObjetivoNotFoundException("Ya existe un vehículo con la placa: " + request.placa());
            }
        }

        Persona propietario = null;
        if (request.idPropietario() != null) {
            propietario = personaRepository.findById(request.idPropietario())
                    .orElseThrow(() -> new ObjetivoNotFoundException("Propietario no encontrado con ID: " + request.idPropietario()));
        }

        Empresa empresa = null;
        if (request.idEmpresa() != null) {
            empresa = empresaRepository.findById(request.idEmpresa())
                    .orElseThrow(() -> new ObjetivoNotFoundException("Empresa no encontrada con ID: " + request.idEmpresa()));
        }

        vehiculo.setPlaca(request.placa());
        vehiculo.setMarca(request.marca());
        vehiculo.setModelo(request.modelo());
        vehiculo.setAnio(request.anio());
        vehiculo.setColor(request.color());
        vehiculo.setTipo(request.tipo());
        vehiculo.setNumeroChasis(request.numeroChasis());
        vehiculo.setNumeroMotor(request.numeroMotor());
        vehiculo.setPropietario(propietario);
        vehiculo.setEmpresa(empresa);
        vehiculo.setEsRobado(request.esRobado());
        vehiculo.setNotas(request.notas());

        vehiculo = vehiculoRepository.save(vehiculo);
        log.info("Vehículo actualizado: {}", vehiculo.getId());

        return VehiculoResponse.fromEntity(vehiculo);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoResponse obtenerPorId(Long id) {
        log.debug("Obteniendo vehículo con ID: {}", id);

        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Vehículo no encontrado con ID: " + id));

        return VehiculoResponse.fromEntity(vehiculo);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoResponse obtenerPorPlaca(String placa) {
        log.debug("Obteniendo vehículo con placa: {}", placa);

        Vehiculo vehiculo = vehiculoRepository.findByPlaca(placa)
                .orElseThrow(() -> new ObjetivoNotFoundException("Vehículo no encontrado con placa: " + placa));

        return VehiculoResponse.fromEntity(vehiculo);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculoResponse> listar(Pageable pageable) {
        log.debug("Listando vehículos con paginación");
        return vehiculoRepository.findAll(pageable)
                .map(VehiculoResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculoResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando vehículos con término: {}", termino);
        return vehiculoRepository.buscarPorTermino(termino, pageable)
                .map(VehiculoResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoResponse> buscarVehiculosRobados() {
        log.debug("Buscando vehículos robados");
        return vehiculoRepository.findByEsRobadoTrue()
                .stream()
                .map(VehiculoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoResponse> obtenerPorPropietario(Long propietarioId) {
        log.debug("Obteniendo vehículos del propietario ID: {}", propietarioId);
        return vehiculoRepository.findByPropietarioId(propietarioId)
                .stream()
                .map(VehiculoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoResponse> obtenerPorEmpresa(Long empresaId) {
        log.debug("Obteniendo vehículos de la empresa ID: {}", empresaId);
        return vehiculoRepository.findByEmpresaId(empresaId)
                .stream()
                .map(VehiculoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando vehículo con ID: {}", id);

        if (!vehiculoRepository.existsById(id)) {
            throw new ObjetivoNotFoundException("Vehículo no encontrado con ID: " + id);
        }

        vehiculoRepository.deleteById(id);
        log.info("Vehículo eliminado: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return vehiculoRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarVehiculosRobados() {
        return vehiculoRepository.countByEsRobadoTrue();
    }
}
