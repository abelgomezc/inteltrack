package com.inteltrack.biometria.repository;

import com.inteltrack.biometria.entity.HuellaDactilar;
import com.inteltrack.biometria.entity.HuellaDactilar.CalidadHuella;
import com.inteltrack.biometria.entity.HuellaDactilar.TipoDedo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con huellas dactilares.
 */
@Repository
public interface HuellaDactilarRepository extends JpaRepository<HuellaDactilar, Long> {

    List<HuellaDactilar> findByPersonaId(Long personaId);

    List<HuellaDactilar> findByPersonaIdAndDedo(Long personaId, TipoDedo dedo);

    Optional<HuellaDactilar> findByHashMinutiae(String hashMinutiae);

    Optional<HuellaDactilar> findByCodigoHuella(String codigoHuella);

    boolean existsByCodigoHuella(String codigoHuella);

    Page<HuellaDactilar> findByCalidad(CalidadHuella calidad, Pageable pageable);

    @Query("SELECT h FROM HuellaDactilar h WHERE h.persona IS NULL")
    List<HuellaDactilar> findHuellasNoIdentificadas();

    @Query("SELECT COUNT(h) FROM HuellaDactilar h WHERE h.persona.id = :personaId")
    long countByPersonaId(@Param("personaId") Long personaId);

    @Query("SELECT COUNT(h) FROM HuellaDactilar h WHERE h.persona IS NULL")
    long countHuellasNoIdentificadas();

    @Query(value = "SELECT * FROM fn_comparar_huella(:hashMinutiae, :umbral)", nativeQuery = true)
    List<Object[]> compararHuella(@Param("hashMinutiae") String hashMinutiae, @Param("umbral") Double umbral);

    @Query("SELECT h FROM HuellaDactilar h WHERE " +
           "h.codigoHuella LIKE CONCAT('%', :termino, '%') OR " +
           "h.origen LIKE CONCAT('%', :termino, '%')")
    Page<HuellaDactilar> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    List<HuellaDactilar> findByCasoOrigenId(Long casoId);
}
