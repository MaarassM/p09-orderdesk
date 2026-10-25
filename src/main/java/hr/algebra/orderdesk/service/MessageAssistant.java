package hr.algebra.orderdesk.service;

// The app talks to the AI only through this interface.
// StubMessageAssistant is a fake used in tests and when there is no API key; GeminiMessageAssistant is the real one.
public interface MessageAssistant {

    // orderFacts: what we really know about the order (status, dates, items), so the AI does not invent anything
    Suggestion suggest(String messageText, String orderFacts);
}
