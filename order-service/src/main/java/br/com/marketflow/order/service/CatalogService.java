package br.com.marketflow.order.service;

import br.com.marketflow.order.client.CatalogClient;
import br.com.marketflow.order.client.CatalogProductDTO;
import br.com.marketflow.order.exception.CatalogUnavailableException;
import br.com.marketflow.order.exception.ProductNotFoundException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CatalogClient catalogClient;

    public CatalogProductDTO findActiveProduct(Long productId) {
        try {
            return catalogClient.findProduct(productId);
        } catch (FeignException.NotFound e) {
            throw new ProductNotFoundException();
        } catch (FeignException e) {
            log.error("Failed to fetch product {} from the catalog.", productId, e);
            throw new CatalogUnavailableException();
        }
    }

}