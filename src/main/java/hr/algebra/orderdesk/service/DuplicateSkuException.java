package hr.algebra.orderdesk.service;

public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("SKU " + sku + " already exists");
    }
}
