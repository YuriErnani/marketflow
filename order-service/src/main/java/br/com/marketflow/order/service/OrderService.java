package br.com.marketflow.order.service;

import br.com.marketflow.order.dto.OrderResponseDTO;
import br.com.marketflow.order.entity.Order;
import br.com.marketflow.order.exception.EmptyCartException;
import br.com.marketflow.order.repository.CartItemRepository;
import br.com.marketflow.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final CatalogService catalogService;
    private final InventoryService inventoryService;

    @Transactional
    public OrderResponseDTO checkout(Long userId) {
        var cartItems = cartItemRepository.findByUserIdOrderByAddedAtAsc(userId);

        if (cartItems.isEmpty())
            throw new EmptyCartException();

        var order = new Order(userId);

        for (var cartItem : cartItems) {
            var product = catalogService.findActiveProduct(cartItem.getProductId());

            order.addItem(product.id(), product.name(), product.price(), cartItem.getQuantity());
        }

        orderRepository.save(order);

        inventoryService.reserve(order.getId(), order.getItems());

        cartItemRepository.deleteByUserId(userId);

        log.info("Order {} created for user {}.", order.getId(), userId);

        return OrderResponseDTO.from(order);
    }

}