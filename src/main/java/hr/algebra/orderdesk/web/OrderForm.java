package hr.algebra.orderdesk.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// What the user types into the order form
public class OrderForm {

    public static final int LINE_ROWS = 5;

    private UUID requestId;

    @NotNull(message = "{order.customer.required}")
    private Long customerId;

    @NotBlank(message = "{order.address.required}")
    private String shippingAddress;

    @Valid
    private List<LineForm> lines = new ArrayList<>();

    public static class LineForm {

        private Long productId;

        @Positive(message = "{order.quantity.positive}")
        private Integer quantity;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    // Fills the form up to 5 rows so there are always empty rows for new products
    public void addEmptyRows() {
        while (lines.size() < LINE_ROWS) {
            lines.add(new LineForm());
        }
    }

    public UUID getRequestId() {
        return requestId;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public List<LineForm> getLines() {
        return lines;
    }

    public void setLines(List<LineForm> lines) {
        this.lines = lines;
    }
}
