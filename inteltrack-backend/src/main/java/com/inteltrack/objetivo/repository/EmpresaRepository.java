package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con empresas.
 */
@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findByRuc(String ruc);

    boolean existsByRuc(String ruc);

    Page<Empresa> findByNivelRiesgo(NivelRiesgo nivelRiesgo, Pageable pageable);

    Page<Empresa> findByEsEmpresaFachadaTrue(Pageable pageable);

    @Query("SELECT e FROM Empresa e WHERE " +
           "LOWER(e.razonSocial) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(e.nombreComercial) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "e.ruc LIKE CONCAT('%', :termino, '%')")
    Page<Empresa> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT e FROM Empresa e WHERE e.nivelRiesgo IN ('ALTO', 'CRITICO')")
    List<Empresa> findEmpresasAltoRiesgo();

    Page<Empresa> findByCiudad(String ciudad, Pageable pageable);

    @Query("SELECT COUNT(e) FROM Empresa e WHERE e.esEmpresaFachada = true")
    long contarEmpresasFachada();

    List<Empresa> findByEsEmpresaFachadaTrue();

    long countByEsEmpresaFachadaTrue();
}
