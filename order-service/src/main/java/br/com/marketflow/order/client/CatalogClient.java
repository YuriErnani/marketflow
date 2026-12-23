package br.com.marketflow.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalog-service", url = "${catalog.url}")
public interface CatalogClient {

    @GetMapping("/api/v1/products/{id}")
    CatalogProductDTO findProduct(@PathVariable("id") Long id);

}