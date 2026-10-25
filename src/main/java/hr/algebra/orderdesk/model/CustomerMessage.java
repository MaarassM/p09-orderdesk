package hr.algebra.orderdesk.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.Instant;

@Entity
public class CustomerMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User customer;

    // Optional: a message does not have to be about an order
    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    private String text;

    @Enumerated(EnumType.STRING)
    private MessageStatus status;

    // What the AI suggested
    @Enumerated(EnumType.STRING)
    private MessageCategory aiCategory;
    private String aiReply;

    // What a clerk approved
    @Enumerated(EnumType.STRING)
    private MessageCategory category;
    private String reply;

    private Instant receivedAt;

    protected CustomerMessage() {
    }

    public CustomerMessage(User customer, Order order, String text) {
        this.customer = customer;
        this.order = order;
        this.text = text;
        this.status = MessageStatus.NEW;
        this.receivedAt = Instant.now();
    }

    // The AI's answer is only stored as a suggestion; it does not count until a clerk approves
    public void saveSuggestion(MessageCategory aiCategory, String aiReply) {
        this.aiCategory = aiCategory;
        this.aiReply = aiReply;
    }

    public void approve(MessageCategory category, String reply) {
        checkIsNew();
        this.category = category;
        this.reply = reply;
        this.status = MessageStatus.APPROVED;
    }

    public void reject() {
        checkIsNew();
        this.status = MessageStatus.REJECTED;
    }

    private void checkIsNew() {
        if (status != MessageStatus.NEW) {
            throw new IllegalStateException("Message " + id + " was already handled");
        }
    }

    public Long getId() {
        return id;
    }

    public User getCustomer() {
        return customer;
    }

    public Order getOrder() {
        return order;
    }

    public String getText() {
        return text;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public MessageCategory getAiCategory() {
        return aiCategory;
    }

    public String getAiReply() {
        return aiReply;
    }

    public MessageCategory getCategory() {
        return category;
    }

    public String getReply() {
        return reply;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }
}
