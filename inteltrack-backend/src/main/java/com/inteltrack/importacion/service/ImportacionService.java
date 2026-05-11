package com.inteltrack.importacion.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inteltrack.importacion.dto.ImportacionResponse;
import com.inteltrack.objetivo.entity.NivelRiesgo;
import com.inteltrack.objetivo.entity.Persona;
import com.inteltrack.objetivo.entity.Empresa;
import com.inteltrack.objetivo.entity.Vehiculo;
import com.inteltrack.objetivo.repository.PersonaRepository;
import com.inteltrack.objetivo.repository.EmpresaRepository;
import com.inteltrack.objetivo.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportacionService {

    private final PersonaRepository personaRepository;
    private final EmpresaRepository empresaRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ImportacionResponse importarPersonas(MultipartFile archivo, String formato) throws IOException {
        long inicio = System.currentTimeMillis();
        List<Map<String, String>> registros = parsearArchivo(archivo, formato);

        List<String> errores = new ArrayList<>();
        List<Long> idsCreados = new ArrayList<>();
        int exitosos = 0;
        int fallidos = 0;

        for (int i = 0; i < registros.size(); i++) {
            Map<String, String> registro = registros.get(i);
            try {
                Persona persona = Persona.builder()
                        .nombres(getValor(registro, "nombres", "nombre"))
                        .apellidos(getValor(registro, "apellidos", "apellido"))
                        .alias(getValor(registro, "alias"))
                        .cedula(getValor(registro, "cedula", "ci", "documento"))
                        .pasaporte(getValor(registro, "pasaporte"))
                        .fechaNacimiento(parsearFecha(getValor(registro, "fechaNacimiento", "fecha_nacimiento", "nacimiento")))
                        .nacionalidad(getValorDefault(registro, "Ecuatoriana", "nacionalidad"))
                        .direccion(getValor(registro, "direccion", "direccionActual"))
                        .ciudad(getValor(registro, "ciudad"))
                        .pais(getValorDefault(registro, "Ecuador", "pais"))
                        .telefono(getValor(registro, "telefono", "telefonoPrincipal", "celular"))
                        .correo(getValor(registro, "correo", "correoElectronico", "email"))
                        .ocupacion(getValor(registro, "ocupacion", "profesion", "trabajo"))
                        .nivelRiesgo(parsearNivelRiesgo(getValor(registro, "nivelRiesgo", "riesgo")))
                        .tieneAntecedentes(parsearBooleano(getValor(registro, "tieneAntecedentes", "antecedentes")))
                        .esBuscado(parsearBooleano(getValor(registro, "esBuscado", "buscado")))
                        .notas(getValor(registro, "notas", "observaciones", "comentarios"))
                        .build();

                // Validar campos requeridos
                if (persona.getNombres() == null || persona.getNombres().isBlank()) {
                    throw new IllegalArgumentException("El campo 'nombres' es requerido");
                }
                if (persona.getApellidos() == null || persona.getApellidos().isBlank()) {
                    throw new IllegalArgumentException("El campo 'apellidos' es requerido");
                }

                // Verificar duplicados por cédula
                if (persona.getCedula() != null && !persona.getCedula().isBlank()) {
                    if (personaRepository.existsByCedula(persona.getCedula())) {
                        throw new IllegalArgumentException("Ya existe una persona con cédula: " + persona.getCedula());
                    }
                }

                persona = personaRepository.save(persona);
                idsCreados.add(persona.getId());
                exitosos++;
                log.debug("Persona importada: {} {}", persona.getNombres(), persona.getApellidos());

            } catch (Exception e) {
                fallidos++;
                errores.add("Fila " + (i + 2) + ": " + e.getMessage());
                log.warn("Error importando fila {}: {}", i + 2, e.getMessage());
            }
        }

        log.info("Importación completada: {} exitosos, {} fallidos de {} total",
                exitosos, fallidos, registros.size());

        return ImportacionResponse.builder()
                .exitosos(exitosos)
                .fallidos(fallidos)
                .total(registros.size())
                .errores(errores)
                .idsCreados(idsCreados)
                .tiempoProcesamiento(System.currentTimeMillis() - inicio)
                .build();
    }

    @Transactional
    public ImportacionResponse importarEmpresas(MultipartFile archivo, String formato) throws IOException {
        long inicio = System.currentTimeMillis();
        List<Map<String, String>> registros = parsearArchivo(archivo, formato);

        List<String> errores = new ArrayList<>();
        List<Long> idsCreados = new ArrayList<>();
        int exitosos = 0;
        int fallidos = 0;

        for (int i = 0; i < registros.size(); i++) {
            Map<String, String> registro = registros.get(i);
            try {
                Empresa empresa = Empresa.builder()
                        .razonSocial(getValor(registro, "razonSocial", "razon_social", "nombre"))
                        .nombreComercial(getValor(registro, "nombreComercial", "nombre_comercial"))
                        .ruc(getValor(registro, "ruc", "identificacion"))
                        .tipo(getValor(registro, "tipo", "tipoEmpresa"))
                        .actividad(getValor(registro, "actividad", "sector"))
                        .pais(getValorDefault(registro, "Ecuador", "pais", "paisRegistro"))
                        .direccion(getValor(registro, "direccion", "direccionPrincipal"))
                        .telefono(getValor(registro, "telefono", "telefonoPrincipal"))
                        .correo(getValor(registro, "correo", "email"))
                        .sitioWeb(getValor(registro, "sitioWeb", "web", "website"))
                        .nivelRiesgo(parsearNivelRiesgo(getValor(registro, "nivelRiesgo", "riesgo")))
                        .notas(getValor(registro, "notas", "observaciones"))
                        .build();

                if (empresa.getRazonSocial() == null || empresa.getRazonSocial().isBlank()) {
                    throw new IllegalArgumentException("El campo 'razonSocial' es requerido");
                }
                if (empresa.getRuc() == null || empresa.getRuc().isBlank()) {
                    throw new IllegalArgumentException("El campo 'ruc' es requerido");
                }

                empresa = empresaRepository.save(empresa);
                idsCreados.add(empresa.getId());
                exitosos++;

            } catch (Exception e) {
                fallidos++;
                errores.add("Fila " + (i + 2) + ": " + e.getMessage());
            }
        }

        return ImportacionResponse.builder()
                .exitosos(exitosos)
                .fallidos(fallidos)
                .total(registros.size())
                .errores(errores)
                .idsCreados(idsCreados)
                .tiempoProcesamiento(System.currentTimeMillis() - inicio)
                .build();
    }

    @Transactional
    public ImportacionResponse importarVehiculos(MultipartFile archivo, String formato) throws IOException {
        long inicio = System.currentTimeMillis();
        List<Map<String, String>> registros = parsearArchivo(archivo, formato);

        List<String> errores = new ArrayList<>();
        List<Long> idsCreados = new ArrayList<>();
        int exitosos = 0;
        int fallidos = 0;

        for (int i = 0; i < registros.size(); i++) {
            Map<String, String> registro = registros.get(i);
            try {
                Vehiculo vehiculo = Vehiculo.builder()
                        .placa(getValor(registro, "placa", "matricula"))
                        .marca(getValor(registro, "marca"))
                        .modelo(getValor(registro, "modelo"))
                        .anio(parsearEntero(getValor(registro, "anio", "año", "year")))
                        .color(getValor(registro, "color"))
                        .tipo(getValor(registro, "tipo", "tipoVehiculo"))
                        .numeroChasis(getValor(registro, "chasis", "vin", "numeroChasis"))
                        .numeroMotor(getValor(registro, "motor", "numeroMotor"))
                        .notas(getValor(registro, "notas", "observaciones"))
                        .build();

                if (vehiculo.getPlaca() == null || vehiculo.getPlaca().isBlank()) {
                    throw new IllegalArgumentException("El campo 'placa' es requerido");
                }

                vehiculo = vehiculoRepository.save(vehiculo);
                idsCreados.add(vehiculo.getId());
                exitosos++;

            } catch (Exception e) {
                fallidos++;
                errores.add("Fila " + (i + 2) + ": " + e.getMessage());
            }
        }

        return ImportacionResponse.builder()
                .exitosos(exitosos)
                .fallidos(fallidos)
                .total(registros.size())
                .errores(errores)
                .idsCreados(idsCreados)
                .tiempoProcesamiento(System.currentTimeMillis() - inicio)
                .build();
    }

    public byte[] generarPlantilla(String tipo, String formato) {
        List<String> columnas = switch (tipo) {
            case "personas" -> List.of("nombres", "apellidos", "cedula", "alias", "fechaNacimiento",
                    "nacionalidad", "direccion", "ciudad", "pais", "telefono", "correo",
                    "ocupacion", "nivelRiesgo", "tieneAntecedentes", "esBuscado", "notas");
            case "empresas" -> List.of("razonSocial", "nombreComercial", "ruc", "tipoEmpresa",
                    "sector", "paisRegistro", "direccion", "telefono", "correo", "sitioWeb",
                    "representanteLegal", "nivelRiesgo", "observaciones");
            case "vehiculos" -> List.of("placa", "marca", "modelo", "anio", "color",
                    "tipoVehiculo", "chasis", "motor", "propietario", "nivelRiesgo", "observaciones");
            default -> List.of();
        };

        if (formato.equals("csv")) {
            return String.join(",", columnas).getBytes(StandardCharsets.UTF_8);
        } else if (formato.equals("json")) {
            try {
                Map<String, String> ejemplo = new LinkedHashMap<>();
                columnas.forEach(col -> ejemplo.put(col, ""));
                return objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsBytes(List.of(ejemplo));
            } catch (Exception e) {
                return "[]".getBytes(StandardCharsets.UTF_8);
            }
        } else {
            // Excel
            try (Workbook workbook = new XSSFWorkbook();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                Sheet sheet = workbook.createSheet("Datos");
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < columnas.size(); i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(columnas.get(i));
                }
                workbook.write(out);
                return out.toByteArray();
            } catch (Exception e) {
                return new byte[0];
            }
        }
    }

    // ============ Métodos auxiliares ============

    private List<Map<String, String>> parsearArchivo(MultipartFile archivo, String formato) throws IOException {
        return switch (formato.toLowerCase()) {
            case "csv" -> parsearCSV(archivo);
            case "json" -> parsearJSON(archivo);
            case "excel", "xlsx", "xls" -> parsearExcel(archivo);
            default -> throw new IllegalArgumentException("Formato no soportado: " + formato);
        };
    }

    private List<Map<String, String>> parsearCSV(MultipartFile archivo) throws IOException {
        List<Map<String, String>> registros = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) return registros;

            String[] headers = headerLine.split(",");
            for (int i = 0; i < headers.length; i++) {
                headers[i] = headers[i].trim().replace("\"", "");
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                Map<String, String> registro = new HashMap<>();
                for (int i = 0; i < headers.length && i < values.length; i++) {
                    String value = values[i].trim().replace("\"", "");
                    if (!value.isEmpty()) {
                        registro.put(headers[i], value);
                    }
                }
                if (!registro.isEmpty()) {
                    registros.add(registro);
                }
            }
        }
        return registros;
    }

    private List<Map<String, String>> parsearJSON(MultipartFile archivo) throws IOException {
        List<Map<String, Object>> rawList = objectMapper.readValue(
                archivo.getInputStream(),
                new TypeReference<>() {}
        );

        List<Map<String, String>> registros = new ArrayList<>();
        for (Map<String, Object> raw : rawList) {
            Map<String, String> registro = new HashMap<>();
            raw.forEach((k, v) -> {
                if (v != null) {
                    registro.put(k, v.toString());
                }
            });
            registros.add(registro);
        }
        return registros;
    }

    private List<Map<String, String>> parsearExcel(MultipartFile archivo) throws IOException {
        List<Map<String, String>> registros = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(archivo.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) return registros;

            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValue(cell));
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> registro = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    String value = cell != null ? getCellValue(cell) : "";
                    if (!value.isEmpty()) {
                        registro.put(headers.get(j), value);
                    }
                }
                if (!registro.isEmpty()) {
                    registros.add(registro);
                }
            }
        }
        return registros;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                double value = cell.getNumericCellValue();
                if (value == Math.floor(value)) {
                    yield String.valueOf((long) value);
                }
                yield String.valueOf(value);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    private String getValor(Map<String, String> registro, String... keys) {
        for (String key : keys) {
            String value = registro.get(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
            // Buscar case-insensitive
            for (Map.Entry<String, String> entry : registro.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(key) && entry.getValue() != null && !entry.getValue().isBlank()) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    private String getValorDefault(Map<String, String> registro, String defaultValue, String... keys) {
        String valor = getValor(registro, keys);
        return valor != null ? valor : defaultValue;
    }

    private LocalDate parsearFecha(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            // Intentar varios formatos
            String[] formatos = {"yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "yyyy/MM/dd"};
            for (String formato : formatos) {
                try {
                    return LocalDate.parse(valor, DateTimeFormatter.ofPattern(formato));
                } catch (Exception ignored) {}
            }
            return LocalDate.parse(valor);
        } catch (Exception e) {
            return null;
        }
    }

    private NivelRiesgo parsearNivelRiesgo(String valor) {
        if (valor == null || valor.isBlank()) return NivelRiesgo.BAJO;
        try {
            return NivelRiesgo.valueOf(valor.toUpperCase());
        } catch (Exception e) {
            return NivelRiesgo.BAJO;
        }
    }

    private Boolean parsearBooleano(String valor) {
        if (valor == null || valor.isBlank()) return false;
        String v = valor.toLowerCase().trim();
        return v.equals("true") || v.equals("si") || v.equals("sí") || v.equals("1") || v.equals("yes");
    }

    private Integer parsearEntero(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
