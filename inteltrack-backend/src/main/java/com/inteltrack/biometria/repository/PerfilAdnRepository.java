package com.inteltrack.biometria.repository;

import com.inteltrack.biometria.entity.PerfilAdn;
import com.inteltrack.biometria.entity.PerfilAdn.TipoMuestra;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con perfiles de ADN.
 */
@Repository
public interface PerfilAdnRepository extends JpaRepository<PerfilAdn, Long> {

    List<PerfilAdn> findByPersonaId(Long personaId);

    Optional<PerfilAdn> findByCodigoAdn(String codigoAdn);

    boolean existsByCodigoAdn(String codigoAdn);

    Page<PerfilAdn> findByTipoMuestra(TipoMuestra tipoMuestra, Pageable pageable);

    @Query("SELECT p FROM PerfilAdn p WHERE p.persona IS NULL")
    List<PerfilAdn> findMuestrasNoIdentificadas();

    @Query("SELECT COUNT(p) FROM PerfilAdn p WHERE p.persona.id = :personaId")
    long countByPersonaId(@Param("personaId") Long personaId);

    @Query("SELECT COUNT(p) FROM PerfilAdn p WHERE p.persona IS NULL")
    long countMuestrasNoIdentificadas();

    @Query(value = "SELECT * FROM fn_comparar_adn(" +
           ":d3s1358, :vwa, :fga, :d8s1179, :d21s11, " +
           ":d18s51, :d5s818, :d13s317, :d7s820, :amelogenina" +
           ")", nativeQuery = true)
    List<Object[]> compararAdn(
            @Param("d3s1358") String d3s1358,
            @Param("vwa") String vwa,
            @Param("fga") String fga,
            @Param("d8s1179") String d8s1179,
            @Param("d21s11") String d21s11,
            @Param("d18s51") String d18s51,
            @Param("d5s818") String d5s818,
            @Param("d13s317") String d13s317,
            @Param("d7s820") String d7s820,
            @Param("amelogenina") String amelogenina
    );

    @Query("SELECT p FROM PerfilAdn p WHERE " +
           "p.codigoAdn LIKE CONCAT('%', :termino, '%') OR " +
           "p.laboratorio LIKE CONCAT('%', :termino, '%') OR " +
           "p.origen LIKE CONCAT('%', :termino, '%')")
    Page<PerfilAdn> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    List<PerfilAdn> findByCasoOrigenId(Long casoId);
}
