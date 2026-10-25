package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

// JSON body for changing an order's status, e.g. {"status": "CONFIRMED"}
public record StatusRequest(@NotNull OrderStatus status) {
}
