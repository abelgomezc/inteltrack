package com.inteltrack.busqueda;

/**
 * Tipos de fuentes de búsqueda OSINT.
 */
public enum TipoFuente {
    // Fuentes internas (base de datos local)
    PERSONAS_INTERNA,
    EMPRESAS_INTERNA,
    VEHICULOS_INTERNA,
    BIOMETRIA_INTERNA,
    CASOS_INTERNA,

    // Fuentes externas (APIs públicas)
    HAVEIBEENPWNED,      // Verificación de correos comprometidos
    WHOIS,               // Información de dominios
    CRTSH,               // Certificados SSL (subdominios)
    SHODAN,              // Dispositivos IoT expuestos
    HUNTER_IO,           // Correos corporativos
    SOCIAL_MEDIA,        // Redes sociales
    GOOGLE_DORKING,      // Búsqueda avanzada Google
    DEHASHED,            // Base de datos de leaks

    // Fuentes gubernamentales simuladas
    REGISTRO_CIVIL,
    REGISTRO_VEHICULAR,
    ANTECEDENTES_PENALES
}
