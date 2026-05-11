package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con vehículos.
 */
@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    Optional<Vehiculo> findByPlaca(String placa);

    Optional<Vehiculo> findByNumeroChasis(String numeroChasis);

    boolean existsByPlaca(String placa);

    boolean existsByNumeroChasis(String numeroChasis);

    Page<Vehiculo> findByEsRobadoTrue(Pageable pageable);

    @Query("SELECT v FROM Vehiculo v WHERE v.propietario.id = :idPersona")
    List<Vehiculo> findByPropietarioId(@Param("idPersona") Long idPersona);

    @Query("SELECT v FROM Vehiculo v WHERE v.empresa.id = :idEmpresa")
    List<Vehiculo> findByEmpresaId(@Param("idEmpresa") Long idEmpresa);

    @Query("SELECT v FROM Vehiculo v WHERE " +
           "UPPER(v.placa) LIKE UPPER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(v.marca) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(v.modelo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "v.numeroChasis LIKE CONCAT('%', :termino, '%')")
    Page<Vehiculo> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT COUNT(v) FROM Vehiculo v WHERE v.esRobado = true")
    long contarRobados();

    List<Vehiculo> findByEsRobadoTrue();

    long countByEsRobadoTrue();
}
