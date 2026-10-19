package hr.algebra.orderdesk.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User customer;

    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private BigDecimal total;

    // Unique per order form, so saving the same form twice creates only one order
    private UUID requestId;

    private Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("changedAt")
    private List<StatusChange> history = new ArrayList<>();

    protected Order() {
    }

    public Order(User customer, String shippingAddress, UUID requestId, User createdBy) {
        this.customer = customer;
        this.shippingAddress = shippingAddress;
        this.requestId = requestId;
        this.status = OrderStatus.PENDING;
        this.total = BigDecimal.ZERO;
        this.createdAt = Instant.now();
        history.add(new StatusChange(this, null, OrderStatus.PENDING, createdBy));
    }

    // Only pending orders can be edited or deleted
    public boolean isEditable() {
        return status == OrderStatus.PENDING;
    }

    public void changeDetails(User customer, String shippingAddress) {
        this.customer = customer;
        this.shippingAddress = shippingAddress;
    }

    public void clearLines() {
        lines.clear();
        total = BigDecimal.ZERO;
    }

    public void addLine(Product product, int quantity) {
        lines.add(new OrderLine(this, product, quantity));
        total = total.add(lines.getLast().lineTotal());
    }

    public void changeStatus(OrderStatus next, User changedBy) {
        if (!status.canChangeTo(next)) {
            throw new IllegalStateException("Cannot change order from " + status + " to " + next);
        }
        history.add(new StatusChange(this, status, next, changedBy));
        status = next;
    }

    public Long getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public List<StatusChange> getHistory() {
        return history;
    }
}
