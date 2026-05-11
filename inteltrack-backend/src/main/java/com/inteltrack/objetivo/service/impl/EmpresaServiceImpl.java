package com.inteltrack.objetivo.service.impl;

import com.inteltrack.config.exception.ObjetivoNotFoundException;
import com.inteltrack.objetivo.dto.EmpresaRequest;
import com.inteltrack.objetivo.dto.EmpresaResponse;
import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import com.inteltrack.objetivo.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de empresas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepository empresaRepository;

    @Override
    public EmpresaResponse crear(EmpresaRequest request) {
        log.info("Creando nueva empresa: {}", request.razonSocial());

        // Verificar si ya existe una empresa con el mismo RUC
        if (request.ruc() != null && empresaRepository.existsByRuc(request.ruc())) {
            throw new ObjetivoNotFoundException("Ya existe una empresa con el RUC: " + request.ruc());
        }

        Empresa empresa = Empresa.builder()
                .razonSocial(request.razonSocial())
                .nombreComercial(request.nombreComercial())
                .ruc(request.ruc())
                .tipo(request.tipo())
                .actividad(request.actividad())
                .direccion(request.direccion())
                .ciudad(request.ciudad())
                .pais(request.pais())
                .telefono(request.telefono())
                .correo(request.correo())
                .sitioWeb(request.sitioWeb())
                .nivelRiesgo(request.nivelRiesgo() != null ? request.nivelRiesgo() : NivelRiesgo.BAJO)
                .esEmpresaFachada(request.esEmpresaFachada() != null ? request.esEmpresaFachada() : false)
                .notas(request.notas())
                .build();

        empresa = empresaRepository.save(empresa);
        log.info("Empresa creada con ID: {}", empresa.getId());

        return EmpresaResponse.fromEntity(empresa);
    }

    @Override
    public EmpresaResponse actualizar(Long id, EmpresaRequest request) {
        log.info("Actualizando empresa con ID: {}", id);

        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Empresa no encontrada con ID: " + id));

        // Verificar RUC duplicado si cambió
        if (request.ruc() != null && !request.ruc().equals(empresa.getRuc())) {
            if (empresaRepository.existsByRuc(request.ruc())) {
                throw new ObjetivoNotFoundException("Ya existe una empresa con el RUC: " + request.ruc());
            }
        }

        empresa.setRazonSocial(request.razonSocial());
        empresa.setNombreComercial(request.nombreComercial());
        empresa.setRuc(request.ruc());
        empresa.setTipo(request.tipo());
        empresa.setActividad(request.actividad());
        empresa.setDireccion(request.direccion());
        empresa.setCiudad(request.ciudad());
        empresa.setPais(request.pais());
        empresa.setTelefono(request.telefono());
        empresa.setCorreo(request.correo());
        empresa.setSitioWeb(request.sitioWeb());
        empresa.setNivelRiesgo(request.nivelRiesgo());
        empresa.setEsEmpresaFachada(request.esEmpresaFachada());
        empresa.setNotas(request.notas());

        empresa = empresaRepository.save(empresa);
        log.info("Empresa actualizada: {}", empresa.getId());

        return EmpresaResponse.fromEntity(empresa);
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse obtenerPorId(Long id) {
        log.debug("Obteniendo empresa con ID: {}", id);

        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new ObjetivoNotFoundException("Empresa no encontrada con ID: " + id));

        return EmpresaResponse.fromEntity(empresa);
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse obtenerPorRuc(String ruc) {
        log.debug("Obteniendo empresa con RUC: {}", ruc);

        Empresa empresa = empresaRepository.findByRuc(ruc)
                .orElseThrow(() -> new ObjetivoNotFoundException("Empresa no encontrada con RUC: " + ruc));

        return EmpresaResponse.fromEntity(empresa);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpresaResponse> listar(Pageable pageable) {
        log.debug("Listando empresas con paginación");
        return empresaRepository.findAll(pageable)
                .map(EmpresaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpresaResponse> buscar(String termino, Pageable pageable) {
        log.debug("Buscando empresas con término: {}", termino);
        return empresaRepository.buscarPorTermino(termino, pageable)
                .map(EmpresaResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpresaResponse> buscarEmpresasFachada() {
        log.debug("Buscando empresas fachada");
        return empresaRepository.findByEsEmpresaFachadaTrue()
                .stream()
                .map(EmpresaResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        log.info("Eliminando empresa con ID: {}", id);

        if (!empresaRepository.existsById(id)) {
            throw new ObjetivoNotFoundException("Empresa no encontrada con ID: " + id);
        }

        empresaRepository.deleteById(id);
        log.info("Empresa eliminada: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarTotal() {
        return empresaRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarEmpresasFachada() {
        return empresaRepository.countByEsEmpresaFachadaTrue();
    }
}
