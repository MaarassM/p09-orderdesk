package hr.algebra.orderdesk.service;

public class AiUnavailableException extends RuntimeException {

    public AiUnavailableException(Throwable cause) {
        super("The AI service is not available", cause);
    }
}
