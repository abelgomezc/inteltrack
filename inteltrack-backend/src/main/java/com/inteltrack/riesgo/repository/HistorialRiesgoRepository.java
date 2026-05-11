package com.inteltrack.riesgo.repository;

import com.inteltrack.riesgo.entity.HistorialRiesgo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistorialRiesgoRepository extends JpaRepository<HistorialRiesgo, Long> {

    List<HistorialRiesgo> findByIdPerfilRiesgoOrderByFechaCalculoDesc(Long idPerfilRiesgo);

    @Query("SELECT h FROM HistorialRiesgo h WHERE h.idPerfilRiesgo = :idPerfil " +
           "AND h.fechaCalculo BETWEEN :desde AND :hasta ORDER BY h.fechaCalculo ASC")
    List<HistorialRiesgo> findByPerfilAndRango(
            @Param("idPerfil") Long idPerfilRiesgo,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta
    );

    @Query("SELECT h FROM HistorialRiesgo h WHERE h.idPerfilRiesgo = :idPerfil " +
           "ORDER BY h.fechaCalculo DESC LIMIT 1")
    HistorialRiesgo findUltimoCambio(@Param("idPerfil") Long idPerfilRiesgo);

    @Query("SELECT h FROM HistorialRiesgo h WHERE h.idPerfilRiesgo = :idPerfil " +
           "ORDER BY h.fechaCalculo DESC LIMIT :limite")
    List<HistorialRiesgo> findUltimosCambios(
            @Param("idPerfil") Long idPerfilRiesgo,
            @Param("limite") int limite
    );
}
