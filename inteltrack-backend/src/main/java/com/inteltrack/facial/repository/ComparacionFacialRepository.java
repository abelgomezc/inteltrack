package com.inteltrack.facial.repository;

import com.inteltrack.facial.entity.ComparacionFacial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ComparacionFacialRepository extends JpaRepository<ComparacionFacial, Long> {

    List<ComparacionFacial> findByIdPerfilReferenciaOrderByFechaComparacionDesc(Long idPerfilReferencia);

    List<ComparacionFacial> findByEsCoincidenciaTrueOrderByPorcentajeSimilitudDesc();

    Page<ComparacionFacial> findByEsCoincidenciaTrue(Pageable pageable);

    @Query("SELECT c FROM ComparacionFacial c WHERE c.porcentajeSimilitud >= :umbral " +
           "ORDER BY c.porcentajeSimilitud DESC")
    List<ComparacionFacial> findPorUmbralSimilitud(@Param("umbral") Double umbral);

    @Query("SELECT c FROM ComparacionFacial c WHERE c.fechaComparacion >= :desde " +
           "ORDER BY c.fechaComparacion DESC")
    List<ComparacionFacial> findRecientes(@Param("desde") LocalDateTime desde);

    @Query("SELECT AVG(c.porcentajeSimilitud) FROM ComparacionFacial c WHERE c.esCoincidencia = true")
    Double calcularPromedioCoincidencias();

    @Query("SELECT AVG(c.tiempoProcesamientoMs) FROM ComparacionFacial c")
    Double calcularTiempoPromedioMs();

    @Query("SELECT COUNT(c) FROM ComparacionFacial c WHERE c.esCoincidencia = true")
    Long contarCoincidencias();

    @Query("SELECT COUNT(c) FROM ComparacionFacial c")
    Long contarTotal();
}
