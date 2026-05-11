package com.inteltrack.auth.repository;

import com.inteltrack.auth.entity.AuditoriaAcceso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones con auditoría de accesos.
 */
@Repository
public interface AuditoriaAccesoRepository extends JpaRepository<AuditoriaAcceso, Long> {

    /**
     * Busca registros de auditoría por usuario.
     */
    Page<AuditoriaAcceso> findByUsuarioIdOrderByFechaCreacionDesc(Long idUsuario, Pageable pageable);

    /**
     * Busca registros de auditoría por acción.
     */
    Page<AuditoriaAcceso> findByAccionContainingIgnoreCaseOrderByFechaCreacionDesc(
            String accion, Pageable pageable);

    /**
     * Busca registros de auditoría en un rango de fechas.
     */
    @Query("SELECT a FROM AuditoriaAcceso a WHERE a.fechaCreacion BETWEEN :inicio AND :fin " +
           "ORDER BY a.fechaCreacion DESC")
    Page<AuditoriaAcceso> findByRangoFechas(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin,
            Pageable pageable);

    /**
     * Busca intentos fallidos de login por IP.
     */
    @Query("SELECT a FROM AuditoriaAcceso a WHERE a.ipOrigen = :ip " +
           "AND a.accion = 'LOGIN_FALLIDO' AND a.fechaCreacion > :desde")
    List<AuditoriaAcceso> findIntentosFallidosPorIp(
            @Param("ip") String ip,
            @Param("desde") LocalDateTime desde);

    /**
     * Cuenta accesos del día por usuario.
     */
    @Query("SELECT COUNT(a) FROM AuditoriaAcceso a WHERE a.usuario.id = :idUsuario " +
           "AND a.accion = 'LOGIN_EXITOSO' AND a.fechaCreacion >= :inicioHoy")
    long contarAccesosHoyPorUsuario(@Param("idUsuario") Long idUsuario, @Param("inicioHoy") LocalDateTime inicioHoy);
}
