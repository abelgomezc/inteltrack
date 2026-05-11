package com.inteltrack.auth.controller;

import com.inteltrack.auth.dto.ActualizarUsuarioRequest;
import com.inteltrack.auth.dto.CrearUsuarioRequest;
import com.inteltrack.auth.dto.UsuarioResponse;
import com.inteltrack.auth.entity.Usuario;
import com.inteltrack.auth.repository.UsuarioRepository;
import com.inteltrack.investigacion.repository.CasoRepository;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import com.inteltrack.objetivo.repository.PersonaRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para operaciones de administración.
 * Solo accesible por usuarios con rol ADMINISTRADOR.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AdminController {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final EmpresaRepository empresaRepository;
    private final CasoRepository casoRepository;
    private final PasswordEncoder passwordEncoder;

    // ==================== USUARIOS ====================

    /**
     * Lista todos los usuarios del sistema.
     * GET /api/v1/admin/usuarios
     */
    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        log.info("Listando todos los usuarios");
        List<UsuarioResponse> usuarios = usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    /**
     * Obtiene un usuario por su ID.
     * GET /api/v1/admin/usuarios/{id}
     */
    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> obtenerUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return ResponseEntity.ok(UsuarioResponse.fromEntity(usuario));
    }

    /**
     * Crea un nuevo usuario.
     * POST /api/v1/admin/usuarios
     */
    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> crearUsuario(@Valid @RequestBody CrearUsuarioRequest request) {
        log.info("Creando usuario: {}", request.nombreUsuario());

        // Verificar que no exista el nombre de usuario
        if (usuarioRepository.existsByNombreUsuario(request.nombreUsuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya existe");
        }

        // Verificar que no exista el correo
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombreUsuario(request.nombreUsuario())
                .nombreCompleto(request.nombreCompleto())
                .correo(request.correo())
                .contrasenaHash(passwordEncoder.encode(request.contrasena()))
                .rol(request.rol())
                .esActivo(true)
                .build();

        usuario = usuarioRepository.save(usuario);
        log.info("Usuario creado con ID: {}", usuario.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.fromEntity(usuario));
    }

    /**
     * Actualiza un usuario existente.
     * PUT /api/v1/admin/usuarios/{id}
     */
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioRequest request
    ) {
        log.info("Actualizando usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        // Verificar correo duplicado (si cambió)
        if (!usuario.getCorreo().equals(request.correo()) && usuarioRepository.existsByCorreo(request.correo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        usuario.setNombreCompleto(request.nombreCompleto());
        usuario.setCorreo(request.correo());
        usuario.setRol(request.rol());

        if (request.esActivo() != null) {
            usuario.setEsActivo(request.esActivo());
        }

        // Solo actualizar contraseña si se proporcionó
        if (request.contrasena() != null && !request.contrasena().isBlank()) {
            usuario.setContrasenaHash(passwordEncoder.encode(request.contrasena()));
        }

        usuario = usuarioRepository.save(usuario);
        log.info("Usuario actualizado: {}", usuario.getNombreUsuario());

        return ResponseEntity.ok(UsuarioResponse.fromEntity(usuario));
    }

    /**
     * Elimina un usuario.
     * DELETE /api/v1/admin/usuarios/{id}
     */
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        log.info("Eliminando usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        // Prevenir eliminar al propio usuario (opcional)
        // O simplemente desactivar en lugar de eliminar
        usuario.setEsActivo(false);
        usuarioRepository.save(usuario);

        log.info("Usuario desactivado: {}", usuario.getNombreUsuario());
        return ResponseEntity.noContent().build();
    }

    // ==================== ESTADÍSTICAS DEL SISTEMA ====================

    /**
     * Obtiene estadísticas generales del sistema.
     * GET /api/v1/admin/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        log.info("Obteniendo estadísticas del sistema");

        Map<String, Object> stats = Map.of(
                "totalUsuarios", usuarioRepository.count(),
                "totalPersonas", personaRepository.count(),
                "totalEmpresas", empresaRepository.count(),
                "totalCasos", casoRepository.count(),
                "ultimaActualizacion", LocalDateTime.now()
        );

        return ResponseEntity.ok(stats);
    }

    // ==================== ACCIONES DEL SISTEMA ====================

    /**
     * Simula limpiar la caché del sistema.
     * POST /api/v1/admin/cache/limpiar
     */
    @PostMapping("/cache/limpiar")
    public ResponseEntity<Map<String, String>> limpiarCache() {
        log.info("Limpiando caché del sistema");
        // En una implementación real, aquí limpiarías Redis o la caché en memoria
        return ResponseEntity.ok(Map.of(
                "mensaje", "Caché limpiada correctamente",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Simula crear un respaldo de la base de datos.
     * POST /api/v1/admin/backup
     */
    @PostMapping("/backup")
    public ResponseEntity<Map<String, String>> crearBackup() {
        log.info("Creando respaldo de la base de datos");
        // En una implementación real, ejecutarías pg_dump o similar
        return ResponseEntity.ok(Map.of(
                "mensaje", "Respaldo creado correctamente",
                "archivo", "backup_" + LocalDateTime.now().toString().replace(":", "-") + ".sql",
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Simula reindexar la búsqueda.
     * POST /api/v1/admin/reindexar
     */
    @PostMapping("/reindexar")
    public ResponseEntity<Map<String, String>> reindexarBusqueda() {
        log.info("Reindexando búsqueda");
        // En una implementación real, aquí reindexarías Elasticsearch o similar
        return ResponseEntity.ok(Map.of(
                "mensaje", "Reindexación completada",
                "registrosIndexados", String.valueOf(personaRepository.count()),
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
