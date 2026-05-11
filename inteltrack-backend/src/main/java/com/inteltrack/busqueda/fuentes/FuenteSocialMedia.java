package com.inteltrack.busqueda.fuentes;

import com.inteltrack.busqueda.FuenteBusqueda;
import com.inteltrack.busqueda.TipoBusqueda;
import com.inteltrack.busqueda.TipoFuente;
import com.inteltrack.busqueda.dto.ResultadoBusqueda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Fuente de búsqueda: Redes Sociales.
 * Busca perfiles en diferentes plataformas usando el username.
 *
 * NOTA: En producción real usaría APIs oficiales o técnicas OSINT avanzadas.
 * Esta implementación simula resultados para demostración.
 */
@Component
@Slf4j
public class FuenteSocialMedia implements FuenteBusqueda {

    @Value("${osint.social.enabled:true}")
    private boolean enabled;

    // Plataformas a verificar
    private static final List<PlataformaSocial> PLATAFORMAS = List.of(
            new PlataformaSocial("Twitter/X", "https://twitter.com/", "x.com"),
            new PlataformaSocial("Instagram", "https://instagram.com/", "instagram.com"),
            new PlataformaSocial("Facebook", "https://facebook.com/", "facebook.com"),
            new PlataformaSocial("LinkedIn", "https://linkedin.com/in/", "linkedin.com"),
            new PlataformaSocial("TikTok", "https://tiktok.com/@", "tiktok.com"),
            new PlataformaSocial("GitHub", "https://github.com/", "github.com"),
            new PlataformaSocial("Reddit", "https://reddit.com/user/", "reddit.com"),
            new PlataformaSocial("Pinterest", "https://pinterest.com/", "pinterest.com"),
            new PlataformaSocial("Telegram", "https://t.me/", "telegram.org"),
            new PlataformaSocial("YouTube", "https://youtube.com/@", "youtube.com")
    );

    @Override
    public TipoFuente getTipo() {
        return TipoFuente.SOCIAL_MEDIA;
    }

    @Override
    public String getNombre() {
        return "Redes Sociales";
    }

    @Override
    public String getDescripcion() {
        return "Búsqueda de perfiles en múltiples plataformas de redes sociales";
    }

    @Override
    public Set<TipoBusqueda> getTiposBusquedaSoportados() {
        return Set.of(TipoBusqueda.USERNAME, TipoBusqueda.PERSONA, TipoBusqueda.GENERAL);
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
        return 7;
    }

    @Override
    public long getTiempoEstimadoMs() {
        return 5000; // Múltiples plataformas
    }

    @Override
    public List<ResultadoBusqueda> buscar(String termino, TipoBusqueda tipoBusqueda, int limite) {
        log.info("Buscando en redes sociales: {}", termino);

        String username = limpiarUsername(termino);
        List<ResultadoBusqueda> resultados = new ArrayList<>();

        for (PlataformaSocial plataforma : PLATAFORMAS) {
            // Simular verificación de existencia (en producción haría request real)
            if (simularExistenciaPerfil(username, plataforma)) {
                resultados.add(crearResultadoPerfil(username, plataforma));
            }

            if (resultados.size() >= limite) break;
        }

        return resultados;
    }

    private String limpiarUsername(String termino) {
        String username = termino.trim().toLowerCase();
        // Remover @ si existe
        if (username.startsWith("@")) {
            username = username.substring(1);
        }
        // Remover espacios
        username = username.replaceAll("\\s+", "");
        return username;
    }

    private boolean simularExistenciaPerfil(String username, PlataformaSocial plataforma) {
        // Simulación: 40-70% de probabilidad según la plataforma
        double probabilidad = switch (plataforma.nombre) {
            case "Twitter/X", "Instagram" -> 0.7;
            case "Facebook", "LinkedIn" -> 0.6;
            case "GitHub" -> 0.4;
            default -> 0.3;
        };
        return Math.random() < probabilidad;
    }

    private ResultadoBusqueda crearResultadoPerfil(String username, PlataformaSocial plataforma) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("username", username);
        datos.put("plataforma", plataforma.nombre);
        datos.put("urlPerfil", plataforma.urlBase + username);
        datos.put("verificado", Math.random() > 0.9); // 10% verificados
        datos.put("seguidores", (int)(Math.random() * 10000));
        datos.put("siguiendo", (int)(Math.random() * 1000));
        datos.put("publicaciones", (int)(Math.random() * 500));
        datos.put("fechaDeteccion", LocalDateTime.now());

        // Simular bio
        datos.put("bio", generarBioFicticia());

        // Simular última actividad
        datos.put("ultimaActividad", LocalDateTime.now().minusDays((long)(Math.random() * 30)));

        Map<String, String> metadatos = new HashMap<>();
        metadatos.put("plataforma", plataforma.nombre);
        metadatos.put("dominio", plataforma.dominio);
        metadatos.put("metodo", "username-enumeration");

        return ResultadoBusqueda.builder()
                .id("social-" + plataforma.nombre.toLowerCase() + "-" + username.hashCode())
                .fuente(TipoFuente.SOCIAL_MEDIA)
                .titulo("📱 " + plataforma.nombre + ": @" + username)
                .descripcion("Perfil encontrado en " + plataforma.nombre + " - " + datos.get("seguidores") + " seguidores")
                .tipo("perfil_social")
                .relevancia(calcularRelevancia(datos))
                .datos(datos)
                .urlReferencia(plataforma.urlBase + username)
                .fechaEncontrado(LocalDateTime.now())
                .esCoincidenciaExacta(true)
                .metadatos(metadatos)
                .build();
    }

    private String generarBioFicticia() {
        List<String> bios = List.of(
                "Emprendedor | Tech enthusiast | Café lover ☕",
                "Viviendo la vida al máximo 🌟",
                "Developer | Open Source | Linux",
                "Fotógrafo amateur | Viajero 🌍",
                "Estudiante de la vida",
                "🇪🇨 Ecuador | Negocios",
                ""
        );
        return bios.get((int)(Math.random() * bios.size()));
    }

    private double calcularRelevancia(Map<String, Object> datos) {
        double base = 0.5;
        int seguidores = (int) datos.get("seguidores");
        if (seguidores > 5000) base += 0.2;
        if (seguidores > 1000) base += 0.1;
        if (Boolean.TRUE.equals(datos.get("verificado"))) base += 0.2;
        return Math.min(base, 1.0);
    }

    private record PlataformaSocial(String nombre, String urlBase, String dominio) {}
}
