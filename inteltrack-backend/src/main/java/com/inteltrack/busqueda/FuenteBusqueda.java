package com.inteltrack.busqueda;

import com.inteltrack.busqueda.dto.ResultadoBusqueda;

import java.util.List;
import java.util.Set;

/**
 * Interfaz Strategy para fuentes de búsqueda OSINT.
 * Cada implementación representa una fuente de datos diferente.
 */
public interface FuenteBusqueda {

    /**
     * Identificador único de la fuente.
     */
    TipoFuente getTipo();

    /**
     * Nombre descriptivo de la fuente.
     */
    String getNombre();

    /**
     * Descripción de qué tipo de datos proporciona esta fuente.
     */
    String getDescripcion();

    /**
     * Tipos de búsqueda que soporta esta fuente.
     */
    Set<TipoBusqueda> getTiposBusquedaSoportados();

    /**
     * Indica si la fuente está disponible/activa.
     */
    boolean estaDisponible();

    /**
     * Indica si es una fuente externa (requiere conexión a API).
     */
    boolean esFuenteExterna();

    /**
     * Prioridad de la fuente (menor = mayor prioridad).
     */
    int getPrioridad();

    /**
     * Ejecuta la búsqueda en esta fuente.
     *
     * @param termino Término de búsqueda
     * @param tipoBusqueda Tipo de búsqueda a realizar
     * @param limite Número máximo de resultados
     * @return Lista de resultados encontrados
     */
    List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite);

    /**
     * Tiempo estimado de respuesta en milisegundos.
     */
    default long getTiempoEstimadoMs() {
        return esFuenteExterna() ? 3000 : 500;
    }

    /**
     * Indica si requiere autenticación.
     */
    default boolean requiereAutenticacion() {
        return false;
    }
}
