package com.inteltrack.objetivo.service.impl;

import com.inteltrack.config.exception.ObjetivoNotFoundException;
import com.inteltrack.objetivo.dto.PropiedadRequest;
import com.inteltrack.objetivo.dto.PropiedadResponse;
import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.entity.Propiedad;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import com.inteltrack.objetivo.repository.PersonaRepository;
import com.inteltrack.objetivo.repository.PropiedadRepository;
import com.inteltrack.objetivo.service.PropiedadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de propiedades.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PropiedadServiceImpl implements PropiedadService {

    private final PropiedadRepository propiedadRepository;
    private final PersonaRepository personaRepository;
    private final EmpresaRepository empresaRepository;

    @Override
    public PropiedadResponse crear(PropiedadRequest request) {
        log.info("Creando nueva propiedad tipo: {}", request.tipo());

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

        Propiedad propiedad = Propiedad.builder()
                .tipo(request.tipo())
                .descripcion(request.descripcion())
                .direccion(request.direccion())
                .ciudad(request.ciudad())
                .pais(request.pais())
                .valorEstimado(request.valorEstimado())
                .numeroCatastral(request.numeroCatastral())
                .propietario(propietario)
                .empresa(empresa)
                .notas(request.notas())
                .build();

        propiedad = propiedadRepository.save(propiedad);
        log.info("Propiedad creada con ID: {}", propiedad.getId());

        return PropiedadResponse.fromEntity(propiedad);
    }

    @Override
    public PropiedadResponse actualizar(Long id, PropiedadRequest request) {
        log.info("Actualizando propiedad con ID: {}", id);

        Propiedad propiedad = propiedadRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Propiedad no encontrada con ID: " + id));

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

        propiedad.setTipo(request.tipo());
        propiedad.setDescripcion(request.descripcion());
        propiedad.setDireccion(request.direccion());
        propiedad.setCiudad(request.ciudad());
        propiedad.setPais(request.pais());
        propiedad.setValorEstimado(request.valorEstimado());
        propiedad.setNumeroCatastral(request.numeroCatastral());
        propiedad.setPropietario(propietario);
        propiedad.setEmpresa(empresa);
        propiedad.setNotas(request.notas());

        propiedad = propiedadRepository.save(propiedad);
        log.info("Propiedad actualizada: {}", propiedad.getId());

        return PropiedadResponse.fromEntity(propiedad);
    }

    @Override
    @Transactional(readOnly = true)
    public PropiedadResponse obtenerPorId(Long id) {
        log.debug("Obteniendo propiedad con ID: {}", id);

        Propiedad propiedad = propiedadRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Propiedad no encontrada con ID: " + id));

        return PropiedadResponse.fromEntity(propiedad);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropiedadResponse> listar(Pageable pageable) {
        log.debug("Listando propiedades con paginación");
        return propiedadRepository.findAll(pageable)
                .map(PropiedadResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropiedadResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando propiedades con término: {}", termino);
        return propiedadRepository.buscarPorTermino(termino, pageable)
                .map(PropiedadResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropiedadResponse> obtenerPorPropietario(Long propietarioId) {
        log.debug("Obteniendo propiedades del propietario ID: {}", propietarioId);
        return propiedadRepository.findByPropietarioId(propietarioId)
                .stream()
                .map(PropiedadResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropiedadResponse> obtenerPorEmpresa(Long empresaId) {
        log.debug("Obteniendo propiedades de la empresa ID: {}", empresaId);
        return propiedadRepository.findByEmpresaId(empresaId)
                .stream()
                .map(PropiedadResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando propiedad con ID: {}", id);

        if (!propiedadRepository.existsById(id)) {
            throw new ObjetivoNotFoundException("Propiedad no encontrada con ID: " + id);
        }

        propiedadRepository.deleteById(id);
        log.info("Propiedad eliminada: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return propiedadRepository.count();
    }
}
