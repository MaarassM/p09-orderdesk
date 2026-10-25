package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

// JSON for one row of the orders list (no lines, so the list needs only one query)
public record OrderSummary(Long id, String customerName, OrderStatus status, BigDecimal total, Instant createdAt) {

    public static OrderSummary from(Order order) {
        return new OrderSummary(order.getId(), order.getCustomer().getFullName(), order.getStatus(),
                order.getTotal(), order.getCreatedAt());
    }
}
