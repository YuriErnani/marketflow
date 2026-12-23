package br.com.marketflow.order.controller;

import br.com.marketflow.order.dto.OrderResponseDTO;
import br.com.marketflow.order.security.AuthenticatedUser;
import br.com.marketflow.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

}