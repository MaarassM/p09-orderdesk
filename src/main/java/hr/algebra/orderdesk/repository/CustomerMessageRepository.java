package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.CustomerMessage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerMessageRepository extends JpaRepository<CustomerMessage, Long> {

    // Newest first, with customer and order loaded in the same query
    @EntityGraph(attributePaths = {"customer", "order"})
    List<CustomerMessage> findAllByOrderByReceivedAtDesc();
}
