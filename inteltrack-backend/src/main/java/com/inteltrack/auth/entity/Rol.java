package com.inteltrack.auth.entity;

/**
 * Roles disponibles en el sistema IntelTrack.
 */
public enum Rol {
    ADMINISTRADOR,  // Acceso total al sistema
    SUPERVISOR,     // Lectura, escritura e importación
    ANALISTA        // Lectura y búsquedas
}
