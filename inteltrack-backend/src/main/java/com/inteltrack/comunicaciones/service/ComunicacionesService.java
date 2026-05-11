package com.inteltrack.comunicaciones.service;

import com.inteltrack.comunicaciones.dto.AnalisisCDR;
import com.inteltrack.comunicaciones.dto.GrafoContactos;
import com.inteltrack.comunicaciones.entity.RegistroLlamada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface ComunicacionesService {

    // CRUD básico
    RegistroLlamada crear(RegistroLlamada registro);
    RegistroLlamada obtenerPorId(Long id);
    void eliminar(Long id);

    // Consultas
    Page<RegistroLlamada> obtenerPorNumero(String numero, Pageable pageable);
    List<RegistroLlamada> obtenerPorPersona(Long idPersona);
    List<RegistroLlamada> obtenerPorNumeroYFechas(String numero, LocalDateTime desde, LocalDateTime hasta);
    List<RegistroLlamada> obtenerPorImei(String imei);
    List<RegistroLlamada> obtenerPorAntena(String antena);

    // Llamadas especiales
    List<RegistroLlamada> obtenerLlamadasSospechosas();
    List<RegistroLlamada> obtenerLlamadasInternacionales();
    List<RegistroLlamada> obtenerLlamadasHorarioInusual(String numero);

    // Análisis CDR completo
    AnalisisCDR analizarCDR(String numero, LocalDateTime desde, LocalDateTime hasta);
    AnalisisCDR analizarCDRPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta);

    // Grafo de contactos
    GrafoContactos generarGrafoContactos(String numero, LocalDateTime desde, LocalDateTime hasta, int profundidad);
    GrafoContactos generarGrafoPersona(Long idPersona, LocalDateTime desde, LocalDateTime hasta);

    // Detección de anomalías
    List<AnalisisCDR.AnomaliaDetectada> detectarAnomalias(String numero, LocalDateTime desde, LocalDateTime hasta);

    // Datos demo
    void generarDatosDemo(int cantidadRegistros);
}
