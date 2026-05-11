package com.inteltrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Clase principal de la aplicacion IntelTrack.
 * Plataforma de Investigacion OSINT con Analisis de Inteligencia Artificial.
 *
 * Sistema desarrollado con fines academicos y de demostracion tecnica.
 * Todos los datos son completamente ficticios.
 */
@SpringBootApplication
@EnableAsync
public class InteltrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(InteltrackApplication.class, args);
    }
}
