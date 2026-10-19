package hr.algebra.orderdesk.service;

import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.OrderLine;
import hr.algebra.orderdesk.model.Product;
import hr.algebra.orderdesk.model.Role;
import hr.algebra.orderdesk.model.User;
import hr.algebra.orderdesk.repository.OrderRepository;
import hr.algebra.orderdesk.repository.ProductRepository;
import hr.algebra.orderdesk.repository.StockItemRepository;
import hr.algebra.orderdesk.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final StockItemRepository stockItemRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository,
                        ProductRepository productRepository, StockItemRepository stockItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional(readOnly = true)
    public Page<Order> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<User> findCustomers() {
        return userRepository.findByRoleOrderByFullName(Role.CUSTOMER);
    }

    @Transactional(readOnly = true)
    public List<Product> findProducts() {
        return productRepository.findAll(Sort.by("name"));
    }

    @Transactional
    public Order create(UUID requestId, Long customerId, String shippingAddress, List<LineRequest> lines, String username) {
        // The same form sent twice: return the order that was already created
        Optional<Order> existing = orderRepository.findByRequestId(requestId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Order order = new Order(findUser(customerId), shippingAddress, requestId, findUser(username));
        for (LineRequest line : lines) {
            order.addLine(findProduct(line.productId()), line.quantity());
        }
        // Save the order first: request_id is unique, so a duplicate request fails here, before touching stock
        orderRepository.saveAndFlush(order);
        reserve(lines);
        return order;
    }

    @Transactional
    public void update(Long id, Long customerId, String shippingAddress, List<LineRequest> lines) {
        Order order = findEditable(id);
        release(order);
        order.clearLines();
        order.changeDetails(findUser(customerId), shippingAddress);
        for (LineRequest line : lines) {
            order.addLine(findProduct(line.productId()), line.quantity());
        }
        reserve(lines);
    }

    @Transactional
    public void delete(Long id) {
        Order order = findEditable(id);
        release(order);
        orderRepository.delete(order);
    }

    // Lines are reserved in product id order, so two orders with the same products cannot block each other
    private void reserve(List<LineRequest> lines) {
        List<LineRequest> sorted = lines.stream().sorted(Comparator.comparing(LineRequest::productId)).toList();
        for (LineRequest line : sorted) {
            if (stockItemRepository.reserve(line.productId(), line.quantity()) == 0) {
                int available = stockItemRepository.findByProductId(line.productId()).available();
                // Throwing rolls back the whole transaction, including the order and earlier reservations
                throw new NotEnoughStockException(line.productId(), available);
            }
        }
    }

    private void release(Order order) {
        for (OrderLine line : order.getLines()) {
            stockItemRepository.release(line.getProduct().getId(), line.getQuantity());
        }
    }

    private Order findEditable(Long id) {
        Order order = findById(id);
        if (!order.isEditable()) {
            throw new IllegalStateException("Only pending orders can be changed");
        }
        return order;
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }
}
