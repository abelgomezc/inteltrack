package com.inteltrack.auth.service;

import com.inteltrack.auth.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Servicio para manejo de tokens JWT.
 * Genera, valida y extrae información de tokens de acceso y refresco.
 */
@Slf4j
@Service
public class JwtService {

    @Value("${inteltrack.jwt.secreto}")
    private String secretoJwt;

    @Value("${inteltrack.jwt.expiracion-acceso}")
    private Long expiracionAcceso;

    @Value("${inteltrack.jwt.expiracion-refresco}")
    private Long expiracionRefresco;

    /**
     * Genera un token de acceso para el usuario.
     */
    public String generarTokenAcceso(Usuario usuario) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", usuario.getRol().name());
        claims.put("nombre", usuario.getNombreCompleto());
        claims.put("correo", usuario.getCorreo());

        return generarToken(claims, usuario.getNombreUsuario(), expiracionAcceso);
    }

    /**
     * Genera un token de refresco único.
     */
    public String generarTokenRefresco() {
        return UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString();
    }

    /**
     * Extrae el nombre de usuario del token.
     */
    public String extraerNombreUsuario(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    /**
     * Extrae el rol del usuario del token.
     */
    public String extraerRol(String token) {
        return extraerClaim(token, claims -> claims.get("rol", String.class));
    }

    /**
     * Extrae la fecha de expiración del token.
     */
    public Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    /**
     * Verifica si el token es válido para el usuario dado.
     */
    public boolean esTokenValido(String token, UserDetails userDetails) {
        try {
            final String nombreUsuario = extraerNombreUsuario(token);
            return nombreUsuario.equals(userDetails.getUsername()) && !estaExpirado(token);
        } catch (Exception e) {
            log.warn("Error validando token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica si el token ha expirado.
     */
    public boolean estaExpirado(String token) {
        try {
            return extraerExpiracion(token).before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Valida la estructura y firma del token.
     */
    public boolean validarToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(obtenerClaveSecreta())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token JWT expirado");
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("Token JWT no soportado");
            return false;
        } catch (MalformedJwtException e) {
            log.warn("Token JWT malformado");
            return false;
        } catch (SignatureException e) {
            log.warn("Firma JWT invalida");
            return false;
        } catch (IllegalArgumentException e) {
            log.warn("Token JWT vacio o nulo");
            return false;
        }
    }

    /**
     * Obtiene la duración del token de acceso en segundos.
     */
    public Long getExpiracionAccesoSegundos() {
        return expiracionAcceso / 1000;
    }

    /**
     * Obtiene la duración del token de refresco en milisegundos.
     */
    public Long getExpiracionRefrescoMs() {
        return expiracionRefresco;
    }

    // ==================== Métodos Privados ====================

    private String generarToken(Map<String, Object> extraClaims, String subject, Long expiracion) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiracion))
                .signWith(obtenerClaveSecreta(), Jwts.SIG.HS256)
                .compact();
    }

    private <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodasLasClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extraerTodasLasClaims(String token) {
        return Jwts.parser()
                .verifyWith(obtenerClaveSecreta())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey obtenerClaveSecreta() {
        byte[] keyBytes = Decoders.BASE64.decode(secretoJwt);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
