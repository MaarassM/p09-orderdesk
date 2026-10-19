package hr.algebra.orderdesk.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class StockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    private Product product;

    private int onShelf;
    private int reserved;

    protected StockItem() {
    }

    public StockItem(Product product, int onShelf) {
        this.product = product;
        this.onShelf = onShelf;
    }

    // How many can still be sold
    public int available() {
        return onShelf - reserved;
    }

    // Used for the stock chip on the products list
    public String level() {
        if (available() == 0) {
            return "OUT_OF_STOCK";
        }
        return available() < 5 ? "LOW_STOCK" : "IN_STOCK";
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public int getOnShelf() {
        return onShelf;
    }

    public void setOnShelf(int onShelf) {
        this.onShelf = onShelf;
    }

    public int getReserved() {
        return reserved;
    }
}
