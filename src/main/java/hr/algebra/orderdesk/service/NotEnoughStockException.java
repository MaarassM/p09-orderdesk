package hr.algebra.orderdesk.service;

public class NotEnoughStockException extends RuntimeException {

    private final Long productId;
    private final int available;

    public NotEnoughStockException(Long productId, int available) {
        super("Only " + available + " in stock for product " + productId);
        this.productId = productId;
        this.available = available;
    }

    public Long getProductId() {
        return productId;
    }

    public int getAvailable() {
        return available;
    }
}
