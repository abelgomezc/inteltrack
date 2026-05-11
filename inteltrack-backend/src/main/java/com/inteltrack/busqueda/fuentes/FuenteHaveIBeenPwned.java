package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Fuente de búsqueda externa: Have I Been Pwned.
 * Verifica si un correo ha sido comprometido en filtraciones de datos.
 *
 * NOTA: En producción real requiere API key de HIBP.
 * Esta implementación simula resultados para demostración.
 */
@Component
@Slf4j
public class FuenteHaveIBeenPwned implements FuenteBusqueda {

    @Value("${osint.hibp.api-key:}")
    private String apiKey;

    @Value("${osint.hibp.enabled:true}")
    private boolean enabled;

    private final RestTemplate restTemplate = new RestTemplate();

    // Simulación de breaches conocidos para demostración
    private static final Map<String, List<String>> BREACHES_SIMULADOS = Map.of(
            "@gmail.com", List.of("LinkedIn-2012", "Adobe-2013", "Dropbox-2016"),
            "@hotmail.com", List.of("MySpace-2016", "LinkedIn-2012"),
            "@yahoo.com", List.of("Yahoo-2013", "Yahoo-2014", "Adobe-2013")
    );

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.HAVEIBEENPWNED;
    }

    @Override
    public String getNombre() {
        return "Have I Been Pwned";
    }

    @Override
    public String getDescripcion() {
        return "Verifica si un correo electrónico ha sido expuesto en filtraciones de datos conocidas";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(TipoBusqueda.CORREO, TipoBusqueda.GENERAL);
    }

    @Override
    public boolean estaDisponible() {
        return enabled;
    }

    @Override
    public boolean esFuenteExterna() {
        return true;
    }

    @Override
    public int getPrioridad() {
        return 5;
    }

    @Override
    public long getTiempoEstimadoMs() {
        return 2000;
    }

    @Override
    public List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite) {
        log.info("Verificando correo en HIBP: {}", termino);

        if (!esCorreoValido(termino)) {
            return Collections.emptyList();
        }

        // Simular búsqueda (en producción usaría la API real de HIBP)
        List<String> breaches = simularBusquedaBreaches(termino);

        if (breaches.isEmpty()) {
            return Collections.emptyList();
        }

        List<ResultadoBusqueda> resultados = new ArrayList<>();

        for (String breach : breaches) {
            Map<String, Object> datos = new LinkedHashMap<>();
            datos.put("correo", termino);
            datos.put("breach", breach);
            datos.put("fechaDeteccion", LocalDateTime.now());
            datos.put("tipoExposicion", determinarTipoExposicion(breach));
            datos.put("datosExpuestos", determinarDatosExpuestos(breach));

            Map<String, String> metadatos = new HashMap<>();
            metadatos.put("fuente", "haveibeenpwned.com");
            metadatos.put("verificado", "true");

            resultados.add(ResultadoBusqueda.builder()
                    .id("hibp-" + termino.hashCode() + "-" + breach.hashCode())
                    .fuente(TipoFuente.HAVEIBEENPWNED)
                    .titulo("⚠️ Correo comprometido en: " + breach)
                    .descripcion("El correo " + termino + " fue expuesto en la filtración " + breach)
                    .tipo("breach")
                    .relevancia(0.85)
                    .datos(datos)
                    .urlReferencia("https://haveibeenpwned.com/account/" + termino)
                    .fechaEncontrado(LocalDateTime.now())
                    .esCoincidenciaExacta(true)
                    .metadatos(metadatos)
                    .build());
        }

        return resultados.stream().limit(limite).toList();
    }

    private boolean esCorreoValido(String termino) {
        return termino != null && termino.contains("@") && termino.contains(".");
    }

    private List<String> simularBusquedaBreaches(String correo) {
        // Simulación basada en dominio del correo
        for (Map.Entry<String, List<String>> entry : BREACHES_SIMULADOS.entrySet()) {
            if (correo.toLowerCase().contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        // 30% de probabilidad de encontrar un breach para otros dominios
        if (Math.random() < 0.3) {
            return List.of("Collection1-2019", "Unknown-Breach-2020");
        }
        return Collections.emptyList();
    }

    private String determinarTipoExposicion(String breach) {
        if (breach.contains("LinkedIn") || breach.contains("MySpace")) {
            return "Red Social";
        } else if (breach.contains("Adobe") || breach.contains("Dropbox")) {
            return "Servicio en la nube";
        } else if (breach.contains("Yahoo")) {
            return "Proveedor de correo";
        }
        return "Filtración masiva";
    }

    private List<String> determinarDatosExpuestos(String breach) {
        List<String> datos = new ArrayList<>();
        datos.add("Correo electrónico");
        datos.add("Contraseña (hash)");

        if (breach.contains("LinkedIn") || breach.contains("Facebook")) {
            datos.add("Nombre completo");
            datos.add("Empleador");
        }
        if (breach.contains("Yahoo") || breach.contains("Adobe")) {
            datos.add("Pregunta de seguridad");
            datos.add("Fecha de nacimiento");
        }
        return datos;
    }
}
