package com.inteltrack.config;

import com.inteltrack.config.dto.ErrorResponse;
import com.inteltrack.config.exception.AuthException;
import com.inteltrack.config.exception.BiometriaException;
import com.inteltrack.config.exception.BusquedaException;
import com.inteltrack.config.exception.ImportacionException;
import com.inteltrack.config.exception.IntelTrackException;
import com.inteltrack.config.exception.InvestigacionException;
import com.inteltrack.config.exception.ObjetivoNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para el API REST.
 * Captura todas las excepciones y las convierte en respuestas JSON estandarizadas.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja todas las excepciones base del sistema IntelTrack.
     */
    @ExceptionHandler(IntelTrackException.class)
    public ResponseEntity<ErrorResponse> handleIntelTrackException(
            IntelTrackException ex, HttpServletRequest request) {
        log.error("IntelTrackException: {} - {}", ex.getCodigo(), ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja excepciones de objetivo no encontrado.
     */
    @ExceptionHandler(ObjetivoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleObjetivoNotFound(
            ObjetivoNotFoundException ex, HttpServletRequest request) {
        log.warn("Objetivo no encontrado: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Maneja excepciones de investigacion.
     */
    @ExceptionHandler(InvestigacionException.class)
    public ResponseEntity<ErrorResponse> handleInvestigacionException(
            InvestigacionException ex, HttpServletRequest request) {
        log.error("Error de investigacion: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja excepciones de importacion con detalle de errores por fila.
     */
    @ExceptionHandler(ImportacionException.class)
    public ResponseEntity<ErrorResponse> handleImportacionException(
            ImportacionException ex, HttpServletRequest request) {
        log.error("Error de importacion: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.builder()
                .codigo(ex.getCodigo())
                .mensaje(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .ruta(request.getRequestURI())
                .erroresPorFila(ex.getErroresPorFila())
                .build();

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja excepciones de biometria.
     */
    @ExceptionHandler(BiometriaException.class)
    public ResponseEntity<ErrorResponse> handleBiometriaException(
            BiometriaException ex, HttpServletRequest request) {
        log.error("Error de biometria: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja excepciones de busqueda OSINT.
     */
    @ExceptionHandler(BusquedaException.class)
    public ResponseEntity<ErrorResponse> handleBusquedaException(
            BusquedaException ex, HttpServletRequest request) {
        log.error("Error de busqueda: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja excepciones de autenticacion.
     */
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ErrorResponse> handleAuthException(
            AuthException ex, HttpServletRequest request) {
        log.warn("Error de autenticacion: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                ex.getCodigo(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(error);
    }

    /**
     * Maneja errores de validacion de campos (@Valid).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.warn("Error de validacion en request");

        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            errores.put(campo, mensaje);
        });

        ErrorResponse error = ErrorResponse.ofValidacion(
                "Error de validacion en los datos enviados",
                request.getRequestURI(),
                errores
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Maneja errores de tipo de argumento invalido.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        log.warn("Error de tipo de argumento: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                "TIPO_ARGUMENTO_INVALIDO",
                String.format("El parametro '%s' tiene un formato invalido", ex.getName()),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Maneja errores de credenciales invalidas de Spring Security.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        log.warn("Intento de login con credenciales invalidas");

        ErrorResponse error = ErrorResponse.of(
                "CREDENCIALES_INVALIDAS",
                "Usuario o contrasena incorrectos",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Maneja errores de autenticacion de Spring Security.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {
        log.warn("Error de autenticacion: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                "ERROR_AUTENTICACION",
                "Error de autenticacion",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Maneja errores de acceso denegado.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Acceso denegado: {}", request.getRequestURI());

        ErrorResponse error = ErrorResponse.of(
                "ACCESO_DENEGADO",
                "No tiene permisos para acceder a este recurso",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * Maneja errores de archivo demasiado grande.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        log.warn("Archivo demasiado grande: {}", ex.getMessage());

        ErrorResponse error = ErrorResponse.of(
                "ARCHIVO_MUY_GRANDE",
                "El archivo excede el tamano maximo permitido de 10MB",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Maneja cualquier otra excepcion no capturada.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        log.error("Error no controlado: ", ex);

        ErrorResponse error = ErrorResponse.of(
                "ERROR_INTERNO",
                "Ha ocurrido un error interno en el servidor",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
