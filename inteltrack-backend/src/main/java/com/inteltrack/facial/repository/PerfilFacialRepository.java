package com.inteltrack.facial.repository;

import com.inteltrack.facial.entity.PerfilFacial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PerfilFacialRepository extends JpaRepository<PerfilFacial, Long> {

    List<PerfilFacial> findByIdPersonaAndActivoTrue(Long idPersona);

    Optional<PerfilFacial> findFirstByIdPersonaAndActivoTrueOrderByFechaCapturaDesc(Long idPersona);

    List<PerfilFacial> findByActivoTrueOrderByFechaCapturaDesc();

    Page<PerfilFacial> findByActivoTrue(Pageable pageable);

    @Query("SELECT p FROM PerfilFacial p WHERE p.activo = true AND p.embeddingFacial IS NOT NULL")
    List<PerfilFacial> findConEmbedding();

    @Query("SELECT p FROM PerfilFacial p WHERE p.activo = true AND p.calidadImagen IN :calidades")
    List<PerfilFacial> findPorCalidad(@Param("calidades") List<PerfilFacial.CalidadImagen> calidades);

    @Query("SELECT COUNT(p) FROM PerfilFacial p WHERE p.activo = true")
    Long contarActivos();

    @Query("SELECT COUNT(p) FROM PerfilFacial p WHERE p.activo = true AND p.embeddingFacial IS NOT NULL")
    Long contarConEmbedding();

    @Query("SELECT p.calidadImagen, COUNT(p) FROM PerfilFacial p WHERE p.activo = true GROUP BY p.calidadImagen")
    List<Object[]> contarPorCalidad();
}
