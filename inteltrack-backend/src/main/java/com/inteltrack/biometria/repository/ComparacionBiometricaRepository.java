package com.inteltrack.biometria.repository;

import com.inteltrack.biometria.entity.ComparacionBiometrica;
import com.inteltrack.biometria.entity.TipoBiometria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones con comparaciones biométricas.
 */
@Repository
public interface ComparacionBiometricaRepository extends JpaRepository<ComparacionBiometrica, Long> {

    Page<ComparacionBiometrica> findByTipoBiometria(TipoBiometria tipoBiometria, Pageable pageable);

    Page<ComparacionBiometrica> findByEsCoincidenciaTrue(Pageable pageable);

    Page<ComparacionBiometrica> findByValidadoFalse(Pageable pageable);

    @Query("SELECT c FROM ComparacionBiometrica c WHERE c.idMuestra1 = :idMuestra OR c.idMuestra2 = :idMuestra")
    List<ComparacionBiometrica> findByMuestra(@Param("idMuestra") Long idMuestra);

    @Query("SELECT c FROM ComparacionBiometrica c WHERE " +
           "c.tipoBiometria = :tipo AND (c.idMuestra1 = :idMuestra OR c.idMuestra2 = :idMuestra)")
    List<ComparacionBiometrica> findByTipoYMuestra(
            @Param("tipo") TipoBiometria tipoBiometria,
            @Param("idMuestra") Long idMuestra);

    @Query("SELECT c FROM ComparacionBiometrica c WHERE " +
           "c.fechaComparacion BETWEEN :desde AND :hasta")
    Page<ComparacionBiometrica> findByRangoFechas(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);

    @Query("SELECT c FROM ComparacionBiometrica c WHERE " +
           "c.esCoincidencia = true AND c.porcentajeCoincidencia >= :umbral")
    List<ComparacionBiometrica> findCoincidenciasAltas(@Param("umbral") java.math.BigDecimal umbral);

    @Query("SELECT COUNT(c) FROM ComparacionBiometrica c WHERE c.esCoincidencia = true")
    long countCoincidencias();

    @Query("SELECT COUNT(c) FROM ComparacionBiometrica c WHERE c.validado = false")
    long countPendientesValidacion();

    @Query("SELECT c.tipoBiometria, COUNT(c) FROM ComparacionBiometrica c GROUP BY c.tipoBiometria")
    List<Object[]> countByTipoBiometria();

    @Query("SELECT AVG(c.porcentajeCoincidencia) FROM ComparacionBiometrica c WHERE c.esCoincidencia = true")
    Double promedioCoincidencias();
}
