package com.inteltrack.busqueda;

/**
 * Tipos de búsqueda OSINT disponibles.
 */
public enum TipoBusqueda {
    PERSONA,           // Búsqueda por nombre, cédula, alias
    CORREO,            // Búsqueda por correo electrónico
    TELEFONO,          // Búsqueda por número telefónico
    DOMINIO,           // Búsqueda por dominio web
    IP,                // Búsqueda por dirección IP
    USERNAME,          // Búsqueda por nombre de usuario
    VEHICULO,          // Búsqueda por placa o chasis
    EMPRESA,           // Búsqueda por RUC o razón social
    BIOMETRIA,         // Búsqueda biométrica
    IMAGEN,            // Búsqueda inversa de imagen
    DOCUMENTO,         // Búsqueda por número de documento
    GENERAL            // Búsqueda general en todas las fuentes
}
