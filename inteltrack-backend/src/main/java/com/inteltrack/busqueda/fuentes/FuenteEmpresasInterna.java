package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Fuente de búsqueda interna para empresas.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FuenteEmpresasInterna implements FuenteBusqueda {

    private final EmpresaRepository empresaRepository;

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.EMPRESAS_INTERNA;
    }

    @Override
    public String getNombre() {
        return "Base de Datos de Empresas";
    }

    @Override
    public String getDescripcion() {
        return "Búsqueda en la base de datos interna de empresas registradas";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(
                TipoBusqueda.EMPRESA,
                TipoBusqueda.DOCUMENTO,
                TipoBusqueda.DOMINIO,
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
        return 1;
    }

    @Override
    public List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite) {
        log.info("Buscando empresas con término: '{}', tipo: {}", termino, tipoBusqueda);

        List<Empresa> empresas = empresaRepository
                .buscarPorTermino(termino, PageRequest.of(0, limite))
                .getContent();

        return empresas.stream()
                .map(this::convertirAResultado)
                .collect(Collectors.toList());
    }

    private ResultadoBusqueda convertirAResultado(Empresa empresa) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", empresa.getId());
        datos.put("razonSocial", empresa.getRazonSocial());
        datos.put("nombreComercial", empresa.getNombreComercial());
        datos.put("ruc", empresa.getRuc());
        datos.put("tipo", empresa.getTipo());
        datos.put("actividad", empresa.getActividad());
        datos.put("direccion", empresa.getDireccion());
        datos.put("ciudad", empresa.getCiudad());
        datos.put("telefono", empresa.getTelefono());
        datos.put("correo", empresa.getCorreo());
        datos.put("sitioWeb", empresa.getSitioWeb());
        datos.put("nivelRiesgo", empresa.getNivelRiesgo().name());
        datos.put("esEmpresaFachada", empresa.getEsEmpresaFachada());

        Map<String, String> metadatos = new HashMap<>();
        metadatos.put("entidad", "Empresa");
        metadatos.put("modulo", "objetivo");

        double relevancia = calcularRelevancia(empresa);

        return ResultadoBusqueda.builder()
                .id("empresa-" + empresa.getId())
                .fuente(TipoFuente.EMPRESAS_INTERNA)
                .titulo(empresa.getNombreMostrar())
                .descripcion(construirDescripcion(empresa))
                .tipo("empresa")
                .relevancia(relevancia)
                .datos(datos)
                .urlReferencia("/empresas/" + empresa.getId())
                .fechaEncontrado(LocalDateTime.now())
                .esCoincidenciaExacta(relevancia > 0.9)
                .metadatos(metadatos)
                .build();
    }

    private String construirDescripcion(Empresa empresa) {
        StringBuilder sb = new StringBuilder();
        if (empresa.getRuc() != null) {
            sb.append("RUC: ").append(empresa.getRuc()).append(" | ");
        }
        if (empresa.getActividad() != null) {
            sb.append(empresa.getActividad()).append(" | ");
        }
        sb.append("Riesgo: ").append(empresa.getNivelRiesgo().name());
        if (empresa.getEsEmpresaFachada()) {
            sb.append(" | ⚠️ EMPRESA FACHADA");
        }
        return sb.toString();
    }

    private double calcularRelevancia(Empresa empresa) {
        double base = 0.5;
        if (empresa.getEsEmpresaFachada()) base += 0.3;
        if (empresa.getNivelRiesgo().ordinal() >= 2) base += 0.15;
        return Math.min(base, 1.0);
    }
}
