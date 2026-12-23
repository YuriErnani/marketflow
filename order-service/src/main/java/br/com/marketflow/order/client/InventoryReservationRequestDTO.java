package br.com.marketflow.order.client;

import java.util.List;

public record InventoryReservationRequestDTO(

        Long orderId,
        List<InventoryReservationItemDTO> items

) {}