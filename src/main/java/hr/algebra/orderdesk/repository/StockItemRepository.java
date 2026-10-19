package hr.algebra.orderdesk.repository;

import hr.algebra.orderdesk.model.StockItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {

    StockItem findByProductId(Long productId);

    // All stock rows with their product in one query, for the products list
    @EntityGraph(attributePaths = "product")
    List<StockItem> findAllByOrderByProductName();

    // Reserves stock only if enough is free. Returns 1 if it worked, 0 if not enough stock.
    // The database does the check and the change in one step, so two buyers cannot get the same last item.
    @Modifying
    @Query("update StockItem s set s.reserved = s.reserved + :quantity "
            + "where s.product.id = :productId and s.onShelf - s.reserved >= :quantity")
    int reserve(Long productId, int quantity);

    @Modifying
    @Query("update StockItem s set s.reserved = s.reserved - :quantity where s.product.id = :productId")
    void release(Long productId, int quantity);

    // Shipped goods leave the shelf: both numbers go down
    @Modifying
    @Query("update StockItem s set s.onShelf = s.onShelf - :quantity, s.reserved = s.reserved - :quantity "
            + "where s.product.id = :productId")
    void ship(Long productId, int quantity);
}
