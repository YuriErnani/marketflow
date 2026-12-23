package br.com.marketflow.order.controller;

import br.com.marketflow.order.dto.AddCartItemRequestDTO;
import br.com.marketflow.order.dto.CartResponseDTO;
import br.com.marketflow.order.dto.UpdateCartItemRequestDTO;
import br.com.marketflow.order.security.AuthenticatedUser;
import br.com.marketflow.order.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cart", description = "Shopping cart of the authenticated customer")
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponseDTO getCart(@AuthenticationPrincipal AuthenticatedUser user) {
        return cartService.getCart(user.id());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponseDTO addItem(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody AddCartItemRequestDTO request) {
        cartService.addItem(user.id(), request);

        return cartService.getCart(user.id());
    }

    @PutMapping("/items/{productId}")
    public CartResponseDTO updateItem(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long productId, @Valid @RequestBody UpdateCartItemRequestDTO request) {
        cartService.updateItem(user.id(), productId, request);

        return cartService.getCart(user.id());
    }

    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long productId) {
        cartService.removeItem(user.id(), productId);
    }

}