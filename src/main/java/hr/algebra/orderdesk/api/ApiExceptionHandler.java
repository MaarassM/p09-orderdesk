package hr.algebra.orderdesk.api;

import hr.algebra.orderdesk.service.AiUnavailableException;
import hr.algebra.orderdesk.service.NotEnoughStockException;
import hr.algebra.orderdesk.service.NotFoundException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// Turns exceptions from the API into status codes with a ProblemDetail JSON body.
// The parent class already handles validation errors (400), a missing header (400) and unreadable JSON (400).
@RestControllerAdvice(basePackages = "hr.algebra.orderdesk.api")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail forbidden(AccessDeniedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // Not allowed in the current state, e.g. editing a shipped order or SHIPPED -> CONFIRMED
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail conflict(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // The request is valid, but there is not enough stock to fulfil it
    @ExceptionHandler(NotEnoughStockException.class)
    public ProblemDetail notEnoughStock(NotEnoughStockException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setProperty("productId", e.getProductId());
        problem.setProperty("available", e.getAvailable());
        return problem;
    }

    // Sorting by a field that does not exist, e.g. ?sort=colour
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail badSort(PropertyReferenceException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // Sort text the database cannot use, e.g. ?sort=["createdAt,desc"] with brackets and quotes
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ProblemDetail badQuery(InvalidDataAccessApiUsageException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid sort or paging parameter");
    }

    @ExceptionHandler(AiUnavailableException.class)
    public ProblemDetail aiUnavailable(AiUnavailableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
