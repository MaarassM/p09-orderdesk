package hr.algebra.orderdesk.service;

import hr.algebra.orderdesk.model.MessageCategory;

// Fake AI with simple keyword rules. Used in tests and when no Gemini API key is set.
public class StubMessageAssistant implements MessageAssistant {

    @Override
    public Suggestion suggest(String messageText, String orderFacts) {
        String text = messageText.toLowerCase();
        MessageCategory category;
        if (text.contains("address") || text.contains("deliver my order to")) {
            category = MessageCategory.ADDRESS_CHANGE;
        } else if (text.contains("refund") || text.contains("money back")) {
            category = MessageCategory.REFUND;
        } else if (text.contains("wrong") || text.contains("instead of")) {
            category = MessageCategory.WRONG_ITEM;
        } else if (text.contains("arrived") || text.contains("where is") || text.contains("late")) {
            category = MessageCategory.DELAY;
        } else {
            category = MessageCategory.OTHER;
        }
        String reply = "Thank you for your message. " + orderFacts + " We will get back to you soon.";
        return new Suggestion(category, reply);
    }
}
