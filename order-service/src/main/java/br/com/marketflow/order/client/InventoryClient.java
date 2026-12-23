package br.com.marketflow.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", url = "${inventory.url}", configuration = InventoryClientConfiguration.class)
public interface InventoryClient {

    @PostMapping("/internal/v1/reservations")
    void reserve(@RequestBody InventoryReservationRequestDTO request);

    @PostMapping("/internal/v1/reservations/{orderId}/release")
    void release(@PathVariable("orderId") Long orderId);

}