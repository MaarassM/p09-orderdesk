package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// JSON for one order with its lines. Built from the entity, so the entity itself never leaves the app.
public record OrderResponse(Long id, Long customerId, String customerName, String shippingAddress,
                            OrderStatus status, BigDecimal total, Instant createdAt, List<Line> lines) {

    public record Line(Long productId, String productName, int quantity, BigDecimal price) {
    }

    public static OrderResponse from(Order order) {
        List<Line> lines = order.getLines().stream()
                .map(line -> new Line(line.getProduct().getId(), line.getProduct().getName(),
                        line.getQuantity(), line.getPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getCustomer().getId(), order.getCustomer().getFullName(),
                order.getShippingAddress(), order.getStatus(), order.getTotal(), order.getCreatedAt(), lines);
    }
}
