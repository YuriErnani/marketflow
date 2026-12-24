package br.com.marketflow.order.service;

import br.com.marketflow.order.client.InventoryClient;
import br.com.marketflow.order.client.InventoryReservationItemDTO;
import br.com.marketflow.order.client.InventoryReservationRequestDTO;
import br.com.marketflow.order.entity.OrderItem;
import br.com.marketflow.order.exception.InventoryUnavailableException;
import br.com.marketflow.order.exception.OutOfStockException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryClient inventoryClient;
    private final JsonMapper jsonMapper;

    public void reserve(Long orderId, List<OrderItem> items) {
        var reservationItems = items
                .stream()
                .map(item -> new InventoryReservationItemDTO(item.getProductId(), item.getQuantity()))
                .toList();

        try {
            inventoryClient.reserve(new InventoryReservationRequestDTO(orderId, reservationItems));
        } catch (FeignException.Conflict e) {
            throw new OutOfStockException(readProductId(e));
        } catch (FeignException.NotFound e) {
            throw new OutOfStockException(null);
        } catch (FeignException e) {
            log.error("Failed to reserve stock for order {}.", orderId, e);
            throw new InventoryUnavailableException();
        }
    }

    private Long readProductId(FeignException e) {
        try {
            var productId = jsonMapper.readTree(e.contentUTF8()).get("productId");

            return productId != null && productId.isNumber() ? productId.longValue() : null;
        } catch (JacksonException ex) {
            return null;
        }
    }

    public void release(Long orderId) {
        try {
            inventoryClient.release(orderId);
        } catch (FeignException.NotFound e) {
            log.warn("No reservation found for order {}. Nothing to release.", orderId);
        } catch (FeignException e) {
            log.error("Failed to release stock for order {}.", orderId, e);
            throw new InventoryUnavailableException();
        }
    }

    public void confirm(Long orderId) {
        try {
            inventoryClient.confirm(orderId);
        } catch (FeignException.NotFound e) {
            log.warn("No reservation found for order {}. Nothing to confirm.", orderId);
        } catch (FeignException e) {
            log.error("Failed to confirm stock for order {}.", orderId, e);
            throw new InventoryUnavailableException();
        }
    }

}