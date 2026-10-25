package hr.algebra.orderdesk.service;

import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

// Real AI: one HTTP call to the Google Gemini API, which answers in a fixed JSON shape
public class GeminiMessageAssistant implements MessageAssistant {

    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";

    private final RestClient restClient = RestClient.create();
    private final JsonMapper jsonMapper;
    private final String apiKey;
    private final String model;

    public GeminiMessageAssistant(JsonMapper jsonMapper, String apiKey, String model) {
        this.jsonMapper = jsonMapper;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public Suggestion suggest(String messageText, String orderFacts) {
        String prompt = """
                You help a clerk in a small online shop answer customer messages.
                1. Choose one category: DELAY, WRONG_ITEM, REFUND, ADDRESS_CHANGE or OTHER.
                2. Write a short, polite reply in the same language as the customer.
                Use only these facts about the order. Never invent dates, prices or tracking numbers:
                %s

                Customer message:
                %s
                """.formatted(orderFacts, messageText);

        // Gemini must answer with JSON like {"category": "DELAY", "reply": "..."}
        Map<String, Object> responseSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "category", Map.of("type", "STRING",
                                "enum", List.of("DELAY", "WRONG_ITEM", "REFUND", "ADDRESS_CHANGE", "OTHER")),
                        "reply", Map.of("type", "STRING")),
                "required", List.of("category", "reply"));
        Map<String, Object> request = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", responseSchema));

        try {
            GeminiResponse response = restClient.post()
                    .uri(URL, model)
                    .header("x-goog-api-key", apiKey)
                    .body(request)
                    .retrieve()
                    .body(GeminiResponse.class);
            String json = response.candidates().getFirst().content().parts().getFirst().text();
            return jsonMapper.readValue(json, Suggestion.class);
        } catch (RuntimeException e) {
            throw new AiUnavailableException(e);
        }
    }

    // Only the parts of Gemini's answer that we need
    record GeminiResponse(List<Candidate> candidates) {
    }

    record Candidate(Content content) {
    }

    record Content(List<Part> parts) {
    }

    record Part(String text) {
    }
}
