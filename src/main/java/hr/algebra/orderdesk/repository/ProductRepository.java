package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
