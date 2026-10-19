package hr.algebra.orderdesk.service;

public class StockBelowReservedException extends RuntimeException {

    private final int reserved;

    public StockBelowReservedException(int reserved) {
        super("Stock cannot be lower than the " + reserved + " reserved items");
        this.reserved = reserved;
    }

    public int getReserved() {
        return reserved;
    }
}
