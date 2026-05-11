package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.IdentidadDigital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con identidades digitales.
 */
@Repository
public interface IdentidadDigitalRepository extends JpaRepository<IdentidadDigital, Long> {

    List<IdentidadDigital> findByPersonaId(Long idPersona);

    @Query("SELECT i FROM IdentidadDigital i WHERE i.plataforma = :plataforma AND i.nombreUsuario = :usuario")
    Optional<IdentidadDigital> findByPlataformaAndNombreUsuario(
            @Param("plataforma") String plataforma,
            @Param("usuario") String usuario);

    List<IdentidadDigital> findByPlataforma(String plataforma);

    @Query("SELECT i FROM IdentidadDigital i WHERE i.correoAsociado = :correo")
    List<IdentidadDigital> findByCorreoAsociado(@Param("correo") String correo);
}
