package hr.algebra.orderdesk.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

// What the admin types into the product form
public class ProductForm {

    @NotBlank(message = "{product.name.required}")
    private String name;

    @NotBlank(message = "{product.sku.required}")
    private String sku;

    @NotNull(message = "{product.price.required}")
    @PositiveOrZero(message = "{product.price.positive}")
    private BigDecimal price;

    @NotNull(message = "{product.onShelf.required}")
    @PositiveOrZero(message = "{product.onShelf.positive}")
    private Integer onShelf;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getOnShelf() {
        return onShelf;
    }

    public void setOnShelf(Integer onShelf) {
        this.onShelf = onShelf;
    }
}
