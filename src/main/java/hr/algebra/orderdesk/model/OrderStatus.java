package hr.algebra.orderdesk.model;

import java.util.Arrays;
import java.util.List;

public enum OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED;

    // The only place that decides which status changes are allowed
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case PENDING -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    // All statuses this one may change to; the order page shows one button for each
    public List<OrderStatus> next() {
        return Arrays.stream(values()).filter(this::canChangeTo).toList();
    }
}
