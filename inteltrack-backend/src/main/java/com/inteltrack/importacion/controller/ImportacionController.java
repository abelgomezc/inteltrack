package com.inteltrack.importacion.controller;

import com.inteltrack.importacion.dto.ImportacionResponse;
import com.inteltrack.importacion.service.ImportacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/importacion")
@RequiredArgsConstructor
@Tag(name = "Importación", description = "Carga masiva de datos desde archivos CSV, JSON y Excel")
public class ImportacionController {

    private final ImportacionService importacionService;

    @PostMapping(value = "/personas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar personas desde archivo CSV, JSON o Excel")
    public ResponseEntity<ImportacionResponse> importarPersonas(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "formato", defaultValue = "csv") String formato) throws IOException {
        return ResponseEntity.ok(importacionService.importarPersonas(archivo, formato));
    }

    @PostMapping(value = "/empresas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar empresas desde archivo")
    public ResponseEntity<ImportacionResponse> importarEmpresas(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "formato", defaultValue = "csv") String formato) throws IOException {
        return ResponseEntity.ok(importacionService.importarEmpresas(archivo, formato));
    }

    @PostMapping(value = "/vehiculos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Importar vehículos desde archivo")
    public ResponseEntity<ImportacionResponse> importarVehiculos(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(value = "formato", defaultValue = "csv") String formato) throws IOException {
        return ResponseEntity.ok(importacionService.importarVehiculos(archivo, formato));
    }

    @GetMapping("/plantilla/{tipo}")
    @Operation(summary = "Descargar plantilla de importación")
    public ResponseEntity<byte[]> descargarPlantilla(
            @PathVariable String tipo,
            @RequestParam(defaultValue = "csv") String formato) {
        byte[] plantilla = importacionService.generarPlantilla(tipo, formato);
        String filename = "plantilla_" + tipo + "." + formato;

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + filename)
                .header("Content-Type", formato.equals("csv") ? "text/csv" :
                        formato.equals("json") ? "application/json" :
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(plantilla);
    }
}
