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
