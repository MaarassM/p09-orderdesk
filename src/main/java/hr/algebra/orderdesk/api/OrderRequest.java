package hr.algebra.orderdesk.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

// JSON body for creating or editing an order. customerId is ignored when a customer sends it (they order for themselves).
public record OrderRequest(
        @NotNull Long customerId,
        @NotBlank String shippingAddress,
        @NotEmpty @Valid List<Line> lines) {

    public record Line(@NotNull Long productId, @NotNull @Positive Integer quantity) {
    }
}
