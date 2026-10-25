package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.service.LineRequest;
import hr.algebra.orderdesk.service.OrderService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

// Same rules as the order pages (it uses the same OrderService), but JSON in and out.
// Errors are turned into status codes by ApiExceptionHandler.
@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    // e.g. GET /api/orders?page=0&size=10&sort=total,desc
    // @ParameterObject makes Swagger show page, size and sort as three separate fields
    @GetMapping
    public PagedModel<OrderSummary> list(
            @ParameterObject
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Principal principal) {
        return new PagedModel<>(orderService.findAll(pageable, principal.getName()).map(OrderSummary::from));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id, Principal principal) {
        return OrderResponse.from(orderService.findById(id, principal.getName()));
    }

    // The client sends its own Idempotency-Key; sending the same key again returns the same order
    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                                @Valid @RequestBody OrderRequest request, Principal principal) {
        Order order = orderService.create(idempotencyKey, request.customerId(), request.shippingAddress(),
                toLines(request), principal.getName());
        return ResponseEntity.created(URI.create("/api/orders/" + order.getId())).body(OrderResponse.from(order));
    }

    @PutMapping("/{id}")
    public OrderResponse update(@PathVariable Long id, @Valid @RequestBody OrderRequest request, Principal principal) {
        orderService.update(id, request.customerId(), request.shippingAddress(), toLines(request), principal.getName());
        return OrderResponse.from(orderService.findById(id, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        orderService.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/status")
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request,
                                      Principal principal) {
        orderService.changeStatus(id, request.status(), principal.getName());
        return OrderResponse.from(orderService.findById(id, principal.getName()));
    }

    private List<LineRequest> toLines(OrderRequest request) {
        return request.lines().stream()
                .map(line -> new LineRequest(line.productId(), line.quantity()))
                .toList();
    }
}
