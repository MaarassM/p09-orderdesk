package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Loads each order's customer in the same query (fixes N+1 on the orders list)
    @Override
    @EntityGraph(attributePaths = "customer")
    Page<Order> findAll(Pageable pageable);

    // Orders of one customer, for the customer's own orders list
    @EntityGraph(attributePaths = "customer")
    Page<Order> findByCustomer(User customer, Pageable pageable);

    Optional<Order> findByRequestId(UUID requestId);
}
