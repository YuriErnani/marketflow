package br.com.marketflow.inventory.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleUnauthenticated(AuthenticationException ex) {
        return createProblem(HttpStatus.UNAUTHORIZED, "Unauthenticated", "A valid token must be sent in the Authorization header.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        return createProblem(HttpStatus.FORBIDDEN, "Access Denied", "You do not have permission to access this resource.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return createProblem(HttpStatus.CONFLICT, "Data Conflict", "The operation conflicts with existing data.");
    }

    @ExceptionHandler(StockNotFoundException.class)
    public ProblemDetail handleStockNotFound(StockNotFoundException ex) {
        return createProblem(HttpStatus.NOT_FOUND, "Stock Not Found", ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleInsufficientStock(InsufficientStockException ex) {
        var problem = createProblem(HttpStatus.CONFLICT, "Insufficient Stock", ex.getMessage());

        problem.setProperty("productId", ex.getProductId());
        problem.setProperty("available", ex.getAvailable());
        problem.setProperty("requested", ex.getRequested());

        return problem;
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ProblemDetail handleReservationNotFound(ReservationNotFoundException ex) {
        return createProblem(HttpStatus.NOT_FOUND, "Reservation Not Found", ex.getMessage());
    }

    @ExceptionHandler(ReservationClosedException.class)
    public ProblemDetail handleReservationClosed(ReservationClosedException ex) {
        return createProblem(HttpStatus.CONFLICT, "Reservation Closed", ex.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex
                .getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        var problem = createProblem(HttpStatus.BAD_REQUEST, "Invalid Data", "One or more fields are invalid.");

        problem.setProperty("errors", errors);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private ProblemDetail createProblem(HttpStatus status, String title, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);

        return problem;
    }

}
