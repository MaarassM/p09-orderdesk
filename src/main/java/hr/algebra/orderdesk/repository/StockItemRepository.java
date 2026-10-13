package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {
}
