package br.com.marketflow.order.service;

import br.com.marketflow.order.client.PaymentStatus;
import br.com.marketflow.order.dto.OrderResponseDTO;
import br.com.marketflow.order.dto.OrderSummaryResponseDTO;
import br.com.marketflow.order.dto.PageResponseDTO;
import br.com.marketflow.order.entity.Order;
import br.com.marketflow.order.entity.OrderStatus;
import br.com.marketflow.order.exception.*;
import br.com.marketflow.order.repository.CartItemRepository;
import br.com.marketflow.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    private final PaymentService paymentService;

    @Transactional
    public OrderResponseDTO checkout(Long userId) {
        var cartItems = cartItemRepository.findByUserIdForCheckout(userId);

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

    @Transactional(readOnly = true)
    public PageResponseDTO<OrderSummaryResponseDTO> findOrders(Long userId, boolean isAdmin, Pageable pageable) {
        var unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        var page = isAdmin ? orderRepository.findAllByOrderByCreatedAtDescIdDesc(unsorted) : orderRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId, unsorted);

        return PageResponseDTO.from(page.map(OrderSummaryResponseDTO::from));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO findById(Long orderId, Long userId, boolean isAdmin) {
        return OrderResponseDTO.from(findVisibleOrder(orderId, userId, isAdmin));
    }

    @Transactional
    public OrderResponseDTO cancel(Long orderId, Long userId, boolean isAdmin) {
        var order = lockVisibleOrder(orderId, userId, isAdmin);

        order.changeStatus(OrderStatus.CANCELED);

        inventoryService.release(order.getId());

        log.info("Order {} canceled.", order.getId());

        return OrderResponseDTO.from(order);
    }

    @Transactional
    public OrderResponseDTO updateStatus(Long orderId, OrderStatus status) {
        if (status != OrderStatus.SHIPPED && status != OrderStatus.DELIVERED)
            throw new StatusNotAllowedException();

        var order = lockVisibleOrder(orderId, null, true);

        order.changeStatus(status);

        log.info("Order {} changed to {}.", order.getId(), status);

        return OrderResponseDTO.from(order);
    }

    private Order findVisibleOrder(Long orderId, Long userId, boolean isAdmin) {
        return orderRepository
                .findWithItemsById(orderId)
                .filter(found -> isAdmin || found.getUserId().equals(userId))
                .orElseThrow(OrderNotFoundException::new);
    }

    private Order lockVisibleOrder(Long orderId, Long userId, boolean isAdmin) {
        return orderRepository
                .findWithLockById(orderId)
                .filter(found -> isAdmin || found.getUserId().equals(userId))
                .orElseThrow(OrderNotFoundException::new);
    }

    @Transactional
    public OrderResponseDTO pay(Long orderId, Long userId) {
        var order = lockVisibleOrder(orderId, userId, false);

        if (!order.getStatus().canTransitionTo(OrderStatus.PAID))
            throw new InvalidStatusTransitionException(order.getStatus(), OrderStatus.PAID);

        var payment = paymentService.charge(order.getId(), order.getTotal());

        if (payment.status() == PaymentStatus.DECLINED)
            throw new PaymentDeclinedException(payment.declineReason());

        inventoryService.confirm(order.getId());

        order.changeStatus(OrderStatus.PAID);

        log.info("Order {} paid with payment {}.", order.getId(), payment.id());

        return OrderResponseDTO.from(order);
    }

}