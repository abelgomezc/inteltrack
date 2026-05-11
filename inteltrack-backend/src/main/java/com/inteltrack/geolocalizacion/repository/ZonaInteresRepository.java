package com.inteltrack.geolocalizacion.repository;

import com.inteltrack.geolocalizacion.entity.ZonaInteres;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ZonaInteresRepository extends JpaRepository<ZonaInteres, Long> {

    Page<ZonaInteres> findByActivaTrue(Pageable pageable);

    List<ZonaInteres> findByTipoZonaAndActivaTrue(ZonaInteres.TipoZona tipoZona);

    List<ZonaInteres> findByNivelRiesgoAndActivaTrue(NivelRiesgo nivelRiesgo);

    List<ZonaInteres> findByCiudadAndActivaTrue(String ciudad);

    List<ZonaInteres> findByIdCaso(Long idCaso);

    @Query("SELECT z FROM ZonaInteres z WHERE z.activa = true ORDER BY z.puntuacionCalor DESC")
    List<ZonaInteres> findZonasCalientesOrdenadas();

    @Query("SELECT z FROM ZonaInteres z WHERE z.tipoZona = 'ZONA_CALIENTE' AND z.activa = true ORDER BY z.puntuacionCalor DESC")
    List<ZonaInteres> findZonasCalientes();

    // Buscar zonas que contengan un punto
    @Query("SELECT z FROM ZonaInteres z WHERE z.activa = true AND " +
           "ABS(z.latitudCentro - :lat) * 111000 < z.radioMetros AND " +
           "ABS(z.longitudCentro - :lon) * 111000 * COS(RADIANS(:lat)) < z.radioMetros")
    List<ZonaInteres> findZonasQueContienenPunto(@Param("lat") Double lat, @Param("lon") Double lon);
}
