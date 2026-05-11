package com.inteltrack.comunicaciones.repository;

import com.inteltrack.comunicaciones.entity.RegistroLlamada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RegistroLlamadaRepository extends JpaRepository<RegistroLlamada, Long> {

    // Por número origen
    List<RegistroLlamada> findByNumeroOrigenOrderByFechaLlamadaDesc(String numeroOrigen);

    Page<RegistroLlamada> findByNumeroOrigen(String numeroOrigen, Pageable pageable);

    // Por número destino
    List<RegistroLlamada> findByNumeroDestinoOrderByFechaLlamadaDesc(String numeroDestino);

    // Por número (origen o destino)
    @Query("SELECT r FROM RegistroLlamada r WHERE r.numeroOrigen = :numero OR r.numeroDestino = :numero " +
           "ORDER BY r.fechaLlamada DESC")
    List<RegistroLlamada> findByNumero(@Param("numero") String numero);

    @Query("SELECT r FROM RegistroLlamada r WHERE r.numeroOrigen = :numero OR r.numeroDestino = :numero")
    Page<RegistroLlamada> findByNumero(@Param("numero") String numero, Pageable pageable);

    // Por persona (origen o destino)
    @Query("SELECT r FROM RegistroLlamada r WHERE r.idPersonaOrigen = :idPersona OR r.idPersonaDestino = :idPersona " +
           "ORDER BY r.fechaLlamada DESC")
    List<RegistroLlamada> findByPersona(@Param("idPersona") Long idPersona);

    // Por rango de fechas y número
    @Query("SELECT r FROM RegistroLlamada r WHERE (r.numeroOrigen = :numero OR r.numeroDestino = :numero) " +
           "AND r.fechaLlamada BETWEEN :desde AND :hasta ORDER BY r.fechaLlamada ASC")
    List<RegistroLlamada> findByNumeroAndRangoFechas(
            @Param("numero") String numero,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Por tipo de llamada
    List<RegistroLlamada> findByTipoLlamadaOrderByFechaLlamadaDesc(RegistroLlamada.TipoLlamada tipoLlamada);

    // Llamadas sospechosas
    List<RegistroLlamada> findByEsSospechosaTrueOrderByFechaLlamadaDesc();

    // Llamadas internacionales
    List<RegistroLlamada> findByEsInternacionalTrueOrderByFechaLlamadaDesc();

    // Por IMEI
    @Query("SELECT r FROM RegistroLlamada r WHERE r.imeiOrigen = :imei OR r.imeiDestino = :imei " +
           "ORDER BY r.fechaLlamada DESC")
    List<RegistroLlamada> findByImei(@Param("imei") String imei);

    // Por antena
    @Query("SELECT r FROM RegistroLlamada r WHERE r.antenaOrigen = :antena OR r.antenDestino = :antena " +
           "ORDER BY r.fechaLlamada DESC")
    List<RegistroLlamada> findByAntena(@Param("antena") String antena);

    // Contactos frecuentes de un número
    @Query(value = "SELECT CASE WHEN numero_origen = :numero THEN numero_destino ELSE numero_origen END as contacto, " +
           "COUNT(*) as total_llamadas, SUM(duracion_segundos) as duracion_total " +
           "FROM registros_llamadas " +
           "WHERE (numero_origen = :numero OR numero_destino = :numero) " +
           "AND fecha_llamada BETWEEN :desde AND :hasta " +
           "GROUP BY contacto ORDER BY total_llamadas DESC LIMIT :limite", nativeQuery = true)
    List<Object[]> findContactosFrecuentes(
            @Param("numero") String numero,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("limite") int limite
    );

    // Llamadas por hora del día
    @Query(value = "SELECT EXTRACT(HOUR FROM fecha_llamada) as hora, COUNT(*) as cantidad " +
           "FROM registros_llamadas WHERE numero_origen = :numero OR numero_destino = :numero " +
           "GROUP BY hora ORDER BY hora", nativeQuery = true)
    List<Object[]> findLlamadasPorHora(@Param("numero") String numero);

    // Llamadas por día de la semana
    @Query(value = "SELECT TO_CHAR(fecha_llamada, 'Day') as dia, COUNT(*) as cantidad " +
           "FROM registros_llamadas WHERE numero_origen = :numero OR numero_destino = :numero " +
           "GROUP BY dia ORDER BY cantidad DESC", nativeQuery = true)
    List<Object[]> findLlamadasPorDiaSemana(@Param("numero") String numero);

    // Antenas más frecuentes
    @Query(value = "SELECT antena_origen as antena, COUNT(*) as cantidad " +
           "FROM registros_llamadas WHERE numero_origen = :numero AND antena_origen IS NOT NULL " +
           "GROUP BY antena ORDER BY cantidad DESC LIMIT 10", nativeQuery = true)
    List<Object[]> findAntenasFrecuentes(@Param("numero") String numero);

    // Red de contactos (grafo)
    @Query(value = "WITH contactos AS (" +
           "  SELECT numero_origen as a, numero_destino as b, COUNT(*) as peso " +
           "  FROM registros_llamadas " +
           "  WHERE fecha_llamada BETWEEN :desde AND :hasta " +
           "  GROUP BY numero_origen, numero_destino" +
           ") " +
           "SELECT a, b, peso FROM contactos WHERE a = :numero OR b = :numero", nativeQuery = true)
    List<Object[]> findRedContactos(
            @Param("numero") String numero,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    // Estadísticas generales
    @Query("SELECT COUNT(r), SUM(r.duracionSegundos), AVG(r.duracionSegundos) " +
           "FROM RegistroLlamada r WHERE r.numeroOrigen = :numero OR r.numeroDestino = :numero")
    Object[] findEstadisticas(@Param("numero") String numero);

    // Llamadas con ubicación (para mapa)
    @Query("SELECT r FROM RegistroLlamada r WHERE " +
           "(r.numeroOrigen = :numero OR r.numeroDestino = :numero) " +
           "AND (r.latitudOrigen IS NOT NULL OR r.latitudDestino IS NOT NULL) " +
           "ORDER BY r.fechaLlamada ASC")
    List<RegistroLlamada> findConUbicacion(@Param("numero") String numero);

    // Detección de anomalías - llamadas en horario inusual (madrugada)
    @Query(value = "SELECT * FROM registros_llamadas " +
           "WHERE (numero_origen = :numero OR numero_destino = :numero) " +
           "AND EXTRACT(HOUR FROM fecha_llamada) BETWEEN 0 AND 5 " +
           "ORDER BY fecha_llamada DESC", nativeQuery = true)
    List<RegistroLlamada> findLlamadasHorarioInusual(@Param("numero") String numero);

    // Detección de patrón ráfaga (muchas llamadas en poco tiempo)
    @Query(value = "SELECT fecha_llamada, COUNT(*) OVER (ORDER BY fecha_llamada RANGE BETWEEN " +
           "INTERVAL '5 minutes' PRECEDING AND CURRENT ROW) as llamadas_5min " +
           "FROM registros_llamadas WHERE numero_origen = :numero " +
           "ORDER BY fecha_llamada", nativeQuery = true)
    List<Object[]> findPatronRafaga(@Param("numero") String numero);
}
