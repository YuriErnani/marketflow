package br.com.marketflow.inventory.service;

import br.com.marketflow.inventory.entity.Stock;
import br.com.marketflow.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;

    @Transactional
    public void createStock(Long productId) {
        if (stockRepository.existsByProductId(productId)) {
            log.info("Stock for product {} already exists. Ignoring duplicate event.", productId);
            return;
        }

        stockRepository.save(new Stock(productId));

        log.info("Stock created for product {}.", productId);
    }

}