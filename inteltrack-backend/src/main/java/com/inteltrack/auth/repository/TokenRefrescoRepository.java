package com.inteltrack.auth.repository;

import com.inteltrack.auth.entity.TokenRefresco;
import com.inteltrack.auth.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones con tokens de refresco.
 */
@Repository
public interface TokenRefrescoRepository extends JpaRepository<TokenRefresco, Long> {

    /**
     * Busca un token por su valor.
     */
    Optional<TokenRefresco> findByToken(String token);

    /**
     * Busca todos los tokens válidos de un usuario.
     */
    @Query("SELECT t FROM TokenRefresco t WHERE t.usuario = :usuario " +
           "AND t.revocado = false AND t.fechaExpiracion > :ahora")
    List<TokenRefresco> findTokensValidosByUsuario(
            @Param("usuario") Usuario usuario,
            @Param("ahora") LocalDateTime ahora);

    /**
     * Revoca todos los tokens de un usuario.
     */
    @Modifying
    @Query("UPDATE TokenRefresco t SET t.revocado = true WHERE t.usuario.id = :idUsuario")
    void revocarTodosLosTokensDelUsuario(@Param("idUsuario") Long idUsuario);

    /**
     * Elimina tokens expirados (limpieza).
     */
    @Modifying
    @Query("DELETE FROM TokenRefresco t WHERE t.fechaExpiracion < :fecha")
    int eliminarTokensExpirados(@Param("fecha") LocalDateTime fecha);

    /**
     * Cuenta tokens activos de un usuario.
     */
    @Query("SELECT COUNT(t) FROM TokenRefresco t WHERE t.usuario.id = :idUsuario " +
           "AND t.revocado = false AND t.fechaExpiracion > :ahora")
    long contarTokensActivosPorUsuario(
            @Param("idUsuario") Long idUsuario,
            @Param("ahora") LocalDateTime ahora);
}
