package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import com.inteltrack.objetivo.entity.Vehiculo;
import com.inteltrack.objetivo.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Fuente de búsqueda interna para vehículos.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FuenteVehiculosInterna implements FuenteBusqueda {

    private final VehiculoRepository vehiculoRepository;

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.VEHICULOS_INTERNA;
    }

    @Override
    public String getNombre() {
        return "Base de Datos de Vehículos";
    }

    @Override
    public String getDescripcion() {
        return "Búsqueda en la base de datos interna de vehículos registrados";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(
                TipoBusqueda.VEHICULO,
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
        log.info("Buscando vehículos con término: '{}', tipo: {}", termino, tipoBusqueda);

        List<Vehiculo> vehiculos = vehiculoRepository
                .buscarPorTermino(termino, PageRequest.of(0, limite))
                .getContent();

        return vehiculos.stream()
                .map(this::convertirAResultado)
                .collect(Collectors.toList());
    }

    private ResultadoBusqueda convertirAResultado(Vehiculo vehiculo) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", vehiculo.getId());
        datos.put("placa", vehiculo.getPlaca());
        datos.put("marca", vehiculo.getMarca());
        datos.put("modelo", vehiculo.getModelo());
        datos.put("anio", vehiculo.getAnio());
        datos.put("color", vehiculo.getColor());
        datos.put("tipo", vehiculo.getTipo());
        datos.put("numeroChasis", vehiculo.getNumeroChasis());
        datos.put("numeroMotor", vehiculo.getNumeroMotor());
        datos.put("esRobado", vehiculo.getEsRobado());

        if (vehiculo.getPropietario() != null) {
            datos.put("propietarioId", vehiculo.getPropietario().getId());
            datos.put("propietarioNombre", vehiculo.getPropietario().getNombreCompleto());
        }
        if (vehiculo.getEmpresa() != null) {
            datos.put("empresaId", vehiculo.getEmpresa().getId());
            datos.put("empresaNombre", vehiculo.getEmpresa().getNombreMostrar());
        }

        Map<String, String> metadatos = new HashMap<>();
        metadatos.put("entidad", "Vehiculo");
        metadatos.put("modulo", "objetivo");

        double relevancia = calcularRelevancia(vehiculo);

        return ResultadoBusqueda.builder()
                .id("vehiculo-" + vehiculo.getId())
                .fuente(TipoFuente.VEHICULOS_INTERNA)
                .titulo(vehiculo.getPlaca() + " - " + vehiculo.getMarca() + " " + vehiculo.getModelo())
                .descripcion(construirDescripcion(vehiculo))
                .tipo("vehiculo")
                .relevancia(relevancia)
                .datos(datos)
                .urlReferencia("/vehiculos/" + vehiculo.getId())
                .fechaEncontrado(LocalDateTime.now())
                .esCoincidenciaExacta(relevancia > 0.9)
                .metadatos(metadatos)
                .build();
    }

    private String construirDescripcion(Vehiculo vehiculo) {
        StringBuilder sb = new StringBuilder();
        sb.append(vehiculo.getColor()).append(" | ");
        sb.append("Año: ").append(vehiculo.getAnio());
        if (vehiculo.getEsRobado()) {
            sb.append(" | 🚨 ROBADO");
        }
        if (vehiculo.getPropietario() != null) {
            sb.append(" | Propietario: ").append(vehiculo.getPropietario().getNombreCompleto());
        }
        return sb.toString();
    }

    private double calcularRelevancia(Vehiculo vehiculo) {
        double base = 0.5;
        if (vehiculo.getEsRobado()) base += 0.4;
        return Math.min(base, 1.0);
    }
}
