package com.inteltrack.geolocalizacion.repository;

import com.inteltrack.geolocalizacion.entity.UbicacionRegistro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UbicacionRegistroRepository extends JpaRepository<UbicacionRegistro, Long> {

    List<UbicacionRegistro> findByIdPersonaOrderByFechaRegistroDesc(Long idPersona);

    List<UbicacionRegistro> findByIdVehiculoOrderByFechaRegistroDesc(Long idVehiculo);

    List<UbicacionRegistro> findByIdCasoOrderByFechaRegistroDesc(Long idCaso);

    @Query("SELECT u FROM UbicacionRegistro u WHERE u.fechaRegistro BETWEEN :desde AND :hasta ORDER BY u.fechaRegistro")
    List<UbicacionRegistro> findByRangoFechas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("SELECT u FROM UbicacionRegistro u WHERE u.idPersona = :idPersona AND u.fechaRegistro BETWEEN :desde AND :hasta ORDER BY u.fechaRegistro")
    List<UbicacionRegistro> findByPersonaYRangoFechas(
            @Param("idPersona") Long idPersona,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);

    // Búsqueda por área geográfica (bounding box)
    @Query("SELECT u FROM UbicacionRegistro u WHERE " +
           "u.latitud BETWEEN :latMin AND :latMax AND " +
           "u.longitud BETWEEN :lonMin AND :lonMax")
    List<UbicacionRegistro> findEnArea(
            @Param("latMin") Double latMin, @Param("latMax") Double latMax,
            @Param("lonMin") Double lonMin, @Param("lonMax") Double lonMax);

    // Ubicaciones cerca de un punto (aproximación sin PostGIS)
    @Query("SELECT u FROM UbicacionRegistro u WHERE " +
           "ABS(u.latitud - :lat) < :deltaLat AND ABS(u.longitud - :lon) < :deltaLon")
    List<UbicacionRegistro> findCercaDePunto(
            @Param("lat") Double latitud,
            @Param("lon") Double longitud,
            @Param("deltaLat") Double deltaLat,
            @Param("deltaLon") Double deltaLon);

    @Query("SELECT u.ciudad, COUNT(u) FROM UbicacionRegistro u WHERE u.idPersona = :idPersona GROUP BY u.ciudad ORDER BY COUNT(u) DESC")
    List<Object[]> contarPorCiudadPersona(@Param("idPersona") Long idPersona);

    @Query("SELECT u FROM UbicacionRegistro u WHERE u.esUbicacionFrecuente = true AND u.idPersona = :idPersona")
    List<UbicacionRegistro> findUbicacionesFrecuentes(@Param("idPersona") Long idPersona);

    Page<UbicacionRegistro> findByEsPuntoInteresTrue(Pageable pageable);

    @Query("SELECT COUNT(u) FROM UbicacionRegistro u WHERE u.idPersona = :idPersona")
    long countByPersona(@Param("idPersona") Long idPersona);
}
