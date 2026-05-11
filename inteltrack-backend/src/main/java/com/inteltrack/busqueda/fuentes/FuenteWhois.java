package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Fuente de búsqueda externa: WHOIS.
 * Obtiene información de registro de dominios.
 *
 * NOTA: En producción real usaría una API WHOIS o conexión directa.
 * Esta implementación simula resultados para demostración.
 */
@Component
@Slf4j
public class FuenteWhois implements FuenteBusqueda {

    @Value("${osint.whois.enabled:true}")
    private boolean enabled;

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.WHOIS;
    }

    @Override
    public String getNombre() {
        return "WHOIS Lookup";
    }

    @Override
    public String getDescripcion() {
        return "Información de registro de dominios: propietario, fechas, servidores DNS";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(TipoBusqueda.DOMINIO, TipoBusqueda.GENERAL);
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
        return 6;
    }

    @Override
    public long getTiempoEstimadoMs() {
        return 3000;
    }

    @Override
    public List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite) {
        log.info("Buscando WHOIS para: {}", termino);

        String dominio = extraerDominio(termino);
        if (dominio == null) {
            return Collections.emptyList();
        }

        // Simular búsqueda WHOIS
        Map<String, Object> datosWhois = simularConsultaWhois(dominio);

        Map<String, String> metadatos = new HashMap<>();
        metadatos.put("protocolo", "WHOIS");
        metadatos.put("servidor", "whois.verisign-grs.com");

        return List.of(ResultadoBusqueda.builder()
                .id("whois-" + dominio.hashCode())
                .fuente(TipoFuente.WHOIS)
                .titulo("Dominio: " + dominio)
                .descripcion(construirDescripcion(datosWhois))
                .tipo("dominio")
                .relevancia(0.75)
                .datos(datosWhois)
                .urlReferencia("https://who.is/whois/" + dominio)
                .fechaEncontrado(LocalDateTime.now())
                .esCoincidenciaExacta(true)
                .metadatos(metadatos)
                .build());
    }

    private String extraerDominio(String termino) {
        String texto = termino.toLowerCase().trim();

        // Remover protocolo si existe
        texto = texto.replaceAll("^https?://", "");
        texto = texto.replaceAll("^www\\.", "");

        // Remover path
        int slashIndex = texto.indexOf('/');
        if (slashIndex > 0) {
            texto = texto.substring(0, slashIndex);
        }

        // Verificar que parece un dominio válido
        if (texto.contains(".") && texto.length() > 3) {
            return texto;
        }

        return null;
    }

    private Map<String, Object> simularConsultaWhois(String dominio) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("dominio", dominio);
        datos.put("registrador", generarRegistrador());
        datos.put("fechaCreacion", LocalDate.now().minusYears((long)(Math.random() * 10 + 1)));
        datos.put("fechaExpiracion", LocalDate.now().plusYears((long)(Math.random() * 3 + 1)));
        datos.put("fechaActualizacion", LocalDate.now().minusMonths((long)(Math.random() * 12)));
        datos.put("estado", "clientTransferProhibited");

        // Información del registrante (simulada, muchos dominios tienen privacy)
        if (Math.random() > 0.6) {
            datos.put("registranteNombre", "REDACTED FOR PRIVACY");
            datos.put("registranteOrganizacion", "Privacy Protection Service");
            datos.put("registrantePais", "US");
            datos.put("privacidadActiva", true);
        } else {
            datos.put("registranteNombre", generarNombreFicticio());
            datos.put("registranteOrganizacion", generarEmpresaFicticia());
            datos.put("registranteCorreo", "admin@" + dominio);
            datos.put("registrantePais", generarPais());
            datos.put("privacidadActiva", false);
        }

        // Servidores DNS
        datos.put("servidoresDns", List.of(
                "ns1." + dominio,
                "ns2." + dominio
        ));

        return datos;
    }

    private String construirDescripcion(Map<String, Object> datos) {
        StringBuilder sb = new StringBuilder();
        sb.append("Registrador: ").append(datos.get("registrador"));
        sb.append(" | Creado: ").append(datos.get("fechaCreacion"));
        if (Boolean.TRUE.equals(datos.get("privacidadActiva"))) {
            sb.append(" | 🔒 Privacidad activa");
        } else {
            sb.append(" | Registrante: ").append(datos.get("registranteNombre"));
        }
        return sb.toString();
    }

    private String generarRegistrador() {
        List<String> registradores = List.of(
                "GoDaddy.com, LLC",
                "NameCheap, Inc.",
                "Google LLC",
                "Cloudflare, Inc.",
                "Amazon Registrar, Inc.",
                "Network Solutions, LLC"
        );
        return registradores.get((int)(Math.random() * registradores.size()));
    }

    private String generarNombreFicticio() {
        List<String> nombres = List.of(
                "Carlos Mendoza", "María García", "John Smith",
                "Ana Rodríguez", "Pedro Sánchez", "Laura Torres"
        );
        return nombres.get((int)(Math.random() * nombres.size()));
    }

    private String generarEmpresaFicticia() {
        List<String> empresas = List.of(
                "Tech Solutions S.A.", "Digital Services LLC",
                "Web Innovations Inc.", "Cloud Systems Corp."
        );
        return empresas.get((int)(Math.random() * empresas.size()));
    }

    private String generarPais() {
        List<String> paises = List.of("EC", "US", "ES", "MX", "CO", "AR");
        return paises.get((int)(Math.random() * paises.size()));
    }
}
