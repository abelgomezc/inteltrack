package com.inteltrack.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuracion para habilitar la auditoria automatica de JPA.
 * Permite que los campos fecha_creacion y fecha_actualizacion
 * se llenen automaticamente.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
