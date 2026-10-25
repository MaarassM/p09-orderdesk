package hr.algebra.orderdesk.service;

import hr.algebra.orderdesk.model.CustomerMessage;
import hr.algebra.orderdesk.model.MessageCategory;
import hr.algebra.orderdesk.model.Order;
import hr.algebra.orderdesk.model.OrderLine;
import hr.algebra.orderdesk.model.StatusChange;
import hr.algebra.orderdesk.repository.CustomerMessageRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// The inbox is for clerks and admins; customers may only send messages
@Service
@PreAuthorize("hasAnyRole('CLERK', 'ADMIN')")
public class MessageService {

    private final CustomerMessageRepository messageRepository;
    private final OrderService orderService;
    private final MessageAssistant messageAssistant;

    public MessageService(CustomerMessageRepository messageRepository, OrderService orderService,
                          MessageAssistant messageAssistant) {
        this.messageRepository = messageRepository;
        this.orderService = orderService;
        this.messageAssistant = messageAssistant;
    }

    @Transactional(readOnly = true)
    public List<CustomerMessage> findAll() {
        return messageRepository.findAllByOrderByReceivedAtDesc();
    }

    @Transactional(readOnly = true)
    public CustomerMessage findById(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Message " + id + " not found"));
    }

    // A customer writes about one of their own orders (findById checks that the order is theirs)
    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public void send(Long orderId, String text, String username) {
        Order order = orderService.findById(orderId, username);
        messageRepository.save(new CustomerMessage(order.getCustomer(), order, text));
    }

    // Asks the AI for a category and a reply, based on the message and the real order facts
    @Transactional
    public Suggestion suggest(Long id) {
        CustomerMessage message = findById(id);
        Suggestion suggestion = messageAssistant.suggest(message.getText(), describeOrder(message.getOrder()));
        message.saveSuggestion(suggestion.category(), suggestion.reply());
        return suggestion;
    }

    // The clerk decides: their category and their (possibly edited) reply are what counts
    @Transactional
    public void approve(Long id, MessageCategory category, String reply) {
        findById(id).approve(category, reply);
    }

    @Transactional
    public void reject(Long id) {
        findById(id).reject();
    }

    // The facts the AI may use, read from the database
    private String describeOrder(Order order) {
        if (order == null) {
            return "The message is not about a specific order.";
        }
        StringBuilder facts = new StringBuilder("Order #" + order.getId() + ", status " + order.getStatus()
                + ", placed on " + order.getCreatedAt().toString().substring(0, 10) + ". Items:");
        for (OrderLine line : order.getLines()) {
            facts.append(" ").append(line.getQuantity()).append(" x ").append(line.getProduct().getName()).append(";");
        }
        StatusChange lastChange = order.getHistory().getLast();
        facts.append(" Last status change: ").append(lastChange.getToStatus())
                .append(" on ").append(lastChange.getChangedAt().toString().substring(0, 10)).append(".");
        return facts.toString();
    }
}
