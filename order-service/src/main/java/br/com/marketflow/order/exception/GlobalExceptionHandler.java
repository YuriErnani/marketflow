package br.com.marketflow.order.exception;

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

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(ProductNotFoundException ex) {
        return createProblem(HttpStatus.NOT_FOUND, "Product Not Found", ex.getMessage());
    }

    @ExceptionHandler(CatalogUnavailableException.class)
    public ProblemDetail handleCatalogUnavailable(CatalogUnavailableException ex) {
        return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "Catalog Unavailable", ex.getMessage());
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ProblemDetail handleCartItemNotFound(CartItemNotFoundException ex) {
        return createProblem(HttpStatus.NOT_FOUND, "Cart Item Not Found", ex.getMessage());
    }

    @ExceptionHandler(QuantityLimitExceededException.class)
    public ProblemDetail handleQuantityLimitExceeded(QuantityLimitExceededException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, "Quantity Limit Exceeded", ex.getMessage());
    }

    @ExceptionHandler(EmptyCartException.class)
    public ProblemDetail handleEmptyCart(EmptyCartException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, "Empty Cart", ex.getMessage());
    }

    @ExceptionHandler(OutOfStockException.class)
    public ProblemDetail handleOutOfStock(OutOfStockException ex) {
        var problem = createProblem(HttpStatus.CONFLICT, "Insufficient Stock", ex.getMessage());

        if (ex.getProductId() != null)
            problem.setProperty("productId", ex.getProductId());

        return problem;
    }

    @ExceptionHandler(InventoryUnavailableException.class)
    public ProblemDetail handleInventoryUnavailable(InventoryUnavailableException ex) {
        return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "Inventory Unavailable", ex.getMessage());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
        return createProblem(HttpStatus.NOT_FOUND, "Order Not Found", ex.getMessage());
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidStatusTransition(InvalidStatusTransitionException ex) {
        var problem = createProblem(HttpStatus.CONFLICT, "Invalid Status Transition", ex.getMessage());

        problem.setProperty("currentStatus", ex.getCurrentStatus());
        problem.setProperty("requestedStatus", ex.getRequestedStatus());

        return problem;
    }

    @ExceptionHandler(StatusNotAllowedException.class)
    public ProblemDetail handleStatusNotAllowed(StatusNotAllowedException ex) {
        return createProblem(HttpStatus.BAD_REQUEST, "Status Not Allowed", ex.getMessage());
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ProblemDetail handlePaymentDeclined(PaymentDeclinedException ex) {
        return createProblem(HttpStatus.PAYMENT_REQUIRED, "Payment Declined", ex.getMessage());
    }

    @ExceptionHandler(PaymentUnavailableException.class)
    public ProblemDetail handlePaymentUnavailable(PaymentUnavailableException ex) {
        return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "Payment Unavailable", ex.getMessage());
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
