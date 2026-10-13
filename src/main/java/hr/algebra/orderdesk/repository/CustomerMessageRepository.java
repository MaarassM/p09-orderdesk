package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.CustomerMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerMessageRepository extends JpaRepository<CustomerMessage, Long> {
}
