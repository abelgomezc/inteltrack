package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.Propiedad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio para operaciones con propiedades.
 */
@Repository
public interface PropiedadRepository extends JpaRepository<Propiedad, Long> {

    @Query("SELECT p FROM Propiedad p WHERE p.propietario.id = :idPersona")
    List<Propiedad> findByPropietarioId(@Param("idPersona") Long idPersona);

    @Query("SELECT p FROM Propiedad p WHERE p.empresa.id = :idEmpresa")
    List<Propiedad> findByEmpresaId(@Param("idEmpresa") Long idEmpresa);

    List<Propiedad> findByCiudad(String ciudad);

    @Query("SELECT p FROM Propiedad p WHERE " +
           "LOWER(p.direccion) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.ciudad) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "p.numeroCatastral LIKE CONCAT('%', :termino, '%') OR " +
           "LOWER(p.tipo) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<Propiedad> buscarPorTermino(@Param("termino") String termino, Pageable pageable);
}
