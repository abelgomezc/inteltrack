package com.inteltrack.ia.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Ollama para análisis con IA local.
 * Ollama permite ejecutar LLMs localmente sin enviar datos a la nube.
 *
 * NOTA: Esta configuración se activa solo si inteltrack.ia.enabled=true
 * y Ollama está instalado y ejecutándose en el sistema.
 */
@Configuration
@ConditionalOnProperty(name = "inteltrack.ia.enabled", havingValue = "true", matchIfMissing = false)
public class OllamaConfig {

    @Value("${spring.ai.ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${spring.ai.ollama.chat.model:llama3}")
    private String defaultModel;

    @Value("${inteltrack.ia.enabled:true}")
    private boolean iaEnabled;

    @Value("${inteltrack.ia.timeout-seconds:120}")
    private int timeoutSeconds;

    /**
     * Cliente de chat para interacción con Ollama.
     */
    @Bean
    public ChatClient chatClient(OllamaChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                    Eres un asistente de análisis de inteligencia criminal especializado.
                    Tu rol es ayudar a los analistas con:
                    - Análisis de casos e investigaciones
                    - Identificación de patrones criminales
                    - Generación de reportes de inteligencia
                    - Extracción de entidades relevantes (personas, lugares, organizaciones)
                    - Correlación de información entre múltiples fuentes

                    Responde siempre en español y de forma profesional.
                    Sé conciso pero completo en tus análisis.
                    Cuando identifiques información crítica, resáltala claramente.
                    """)
                .build();
    }

    public boolean isIaEnabled() {
        return iaEnabled;
    }

    public String getOllamaBaseUrl() {
        return ollamaBaseUrl;
    }

    public String getDefaultModel() {
        return defaultModel;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }
}
