package hr.algebra.orderdesk.service;

// One product and quantity that should go into an order
public record LineRequest(Long productId, int quantity) {
}
