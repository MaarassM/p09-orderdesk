package hr.algebra.orderdesk.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class AiConfig {

    // No API key → the fake AI, so every screen works without Gemini
    @Bean
    public MessageAssistant messageAssistant(@Value("${gemini.api-key}") String apiKey,
                                             @Value("${gemini.model}") String model,
                                             JsonMapper jsonMapper) {
        if (apiKey.isBlank()) {
            return new StubMessageAssistant();
        }
        return new GeminiMessageAssistant(jsonMapper, apiKey, model);
    }
}
