package hr.algebra.orderdesk.service;

import hr.algebra.orderdesk.model.Product;
import hr.algebra.orderdesk.model.StockItem;
import hr.algebra.orderdesk.repository.ProductRepository;
import hr.algebra.orderdesk.repository.StockItemRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// Products and stock are managed only by admins
@Service
@PreAuthorize("hasRole('ADMIN')")
public class ProductService {

    private final ProductRepository productRepository;
    private final StockItemRepository stockItemRepository;

    public ProductService(ProductRepository productRepository, StockItemRepository stockItemRepository) {
        this.productRepository = productRepository;
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional(readOnly = true)
    public List<StockItem> findAll() {
        return stockItemRepository.findAllByOrderByProductName();
    }

    @Transactional(readOnly = true)
    public StockItem findByProductId(Long productId) {
        StockItem stock = stockItemRepository.findByProductId(productId);
        if (stock == null) {
            throw new NotFoundException("Product " + productId + " not found");
        }
        return stock;
    }

    @Transactional
    public void create(String sku, String name, BigDecimal price, int onShelf) {
        checkSkuIsFree(sku, null);
        Product product = productRepository.save(new Product(sku, name, price));
        stockItemRepository.save(new StockItem(product, onShelf));
    }

    @Transactional
    public void update(Long productId, String sku, String name, BigDecimal price, int onShelf) {
        StockItem stock = findByProductId(productId);
        checkSkuIsFree(sku, productId);
        // Items already promised to orders must stay on the shelf
        if (onShelf < stock.getReserved()) {
            throw new StockBelowReservedException(stock.getReserved());
        }
        Product product = stock.getProduct();
        product.setSku(sku);
        product.setName(name);
        product.setPrice(price);
        stock.setOnShelf(onShelf);
    }

    private void checkSkuIsFree(String sku, Long productId) {
        Optional<Product> existing = productRepository.findBySku(sku);
        if (existing.isPresent() && !existing.get().getId().equals(productId)) {
            throw new DuplicateSkuException(sku);
        }
    }
}
