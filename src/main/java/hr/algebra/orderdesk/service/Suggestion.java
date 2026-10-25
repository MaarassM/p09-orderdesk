package hr.algebra.orderdesk.service;

import hr.algebra.orderdesk.model.MessageCategory;

// What the AI suggests for one customer message
public record Suggestion(MessageCategory category, String reply) {
}
