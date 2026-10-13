package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Loads each order's customer in the same query (fixes N+1 on the orders list)
    @Override
    @EntityGraph(attributePaths = "customer")
    Page<Order> findAll(Pageable pageable);
}
