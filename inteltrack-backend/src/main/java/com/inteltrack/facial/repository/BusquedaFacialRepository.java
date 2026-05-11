package com.inteltrack.facial.repository;

import com.inteltrack.facial.entity.BusquedaFacial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BusquedaFacialRepository extends JpaRepository<BusquedaFacial, Long> {

    Page<BusquedaFacial> findAllByOrderByFechaBusquedaDesc(Pageable pageable);

    List<BusquedaFacial> findByCoincidenciasEncontradasGreaterThanOrderByFechaBusquedaDesc(Integer minimo);

    @Query("SELECT b FROM BusquedaFacial b WHERE b.fechaBusqueda >= :desde ORDER BY b.fechaBusqueda DESC")
    List<BusquedaFacial> findRecientes(@Param("desde") LocalDateTime desde);

    @Query("SELECT b FROM BusquedaFacial b WHERE b.realizadoPor = :usuario ORDER BY b.fechaBusqueda DESC")
    List<BusquedaFacial> findPorUsuario(@Param("usuario") String usuario);

    @Query("SELECT AVG(b.tiempoTotalMs) FROM BusquedaFacial b")
    Double calcularTiempoPromedioMs();

    @Query("SELECT SUM(b.coincidenciasEncontradas) FROM BusquedaFacial b")
    Long contarTotalCoincidencias();

    @Query("SELECT COUNT(b) FROM BusquedaFacial b")
    Long contarTotalBusquedas();
}
