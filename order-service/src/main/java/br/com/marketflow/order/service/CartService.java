package br.com.marketflow.order.service;

import br.com.marketflow.order.dto.AddCartItemRequestDTO;
import br.com.marketflow.order.dto.CartItemResponseDTO;
import br.com.marketflow.order.dto.CartResponseDTO;
import br.com.marketflow.order.dto.UpdateCartItemRequestDTO;
import br.com.marketflow.order.entity.CartItem;
import br.com.marketflow.order.exception.CartItemNotFoundException;
import br.com.marketflow.order.exception.ProductNotFoundException;
import br.com.marketflow.order.exception.QuantityLimitExceededException;
import br.com.marketflow.order.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final int MAX_QUANTITY_PER_PRODUCT = 100;

    private final CartItemRepository cartItemRepository;
    private final CatalogService catalogService;

    public CartResponseDTO getCart(Long userId) {
        var items = cartItemRepository
                .findByUserIdOrderByAddedAtAsc(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        var total = items
                .stream()
                .map(CartItemResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDTO(items, total);
    }

    @Transactional
    public void addItem(Long userId, AddCartItemRequestDTO request) {
        catalogService.findActiveProduct(request.productId());

        cartItemRepository
                .findByUserIdAndProductId(userId, request.productId())
                .ifPresentOrElse(
                        item -> {
                            if (item.getQuantity() + request.quantity() > MAX_QUANTITY_PER_PRODUCT) {
                                throw new QuantityLimitExceededException(MAX_QUANTITY_PER_PRODUCT);
                            }

                            item.increaseQuantity(request.quantity());
                        },
                        () -> cartItemRepository.save(new CartItem(userId, request.productId(), request.quantity()))
                );
    }

    @Transactional
    public void updateItem(Long userId, Long productId, UpdateCartItemRequestDTO request) {
        findItem(userId, productId).changeQuantity(request.quantity());
    }

    @Transactional
    public void removeItem(Long userId, Long productId) {
        cartItemRepository.delete(findItem(userId, productId));
    }

    private CartItem findItem(Long userId, Long productId) {
        return cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElseThrow(CartItemNotFoundException::new);
    }

    private CartItemResponseDTO toResponse(CartItem item) {
        try {
            var product = catalogService.findActiveProduct(item.getProductId());

            return CartItemResponseDTO.available(item, product);
        } catch (ProductNotFoundException e) {
            return CartItemResponseDTO.unavailable(item);
        }
    }

}