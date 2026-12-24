package br.com.marketflow.order.controller;

import br.com.marketflow.order.dto.OrderResponseDTO;
import br.com.marketflow.order.dto.OrderSummaryResponseDTO;
import br.com.marketflow.order.dto.PageResponseDTO;
import br.com.marketflow.order.dto.UpdateOrderStatusRequestDTO;
import br.com.marketflow.order.security.AuthenticatedUser;
import br.com.marketflow.order.security.Role;
import br.com.marketflow.order.service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Orders", description = "Checkout, order queries, cancellation and status changes")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO checkout(@AuthenticationPrincipal AuthenticatedUser user) {
        return orderService.checkout(user.id());
    }

    @GetMapping
    public PageResponseDTO<OrderSummaryResponseDTO> findOrders(@AuthenticationPrincipal AuthenticatedUser user, @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return orderService.findOrders(user.id(), isAdmin(user), pageable);
    }

    @GetMapping("/{id}")
    public OrderResponseDTO findById(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        return orderService.findById(id, user.id(), isAdmin(user));
    }

    @PostMapping("/{id}/pay")
    public OrderResponseDTO pay(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        return orderService.pay(id, user.id());
    }

    @PostMapping("/{id}/cancel")
    public OrderResponseDTO cancel(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedUser user) {
        return orderService.cancel(id, user.id(), isAdmin(user));
    }

    @PatchMapping("/{id}/status")
    public OrderResponseDTO updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequestDTO request) {
        return orderService.updateStatus(id, request.status());
    }

    private boolean isAdmin(AuthenticatedUser user) {
        return user.role() == Role.ADMIN;
    }

}