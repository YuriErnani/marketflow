package br.com.marketflow.inventory.service;

import br.com.marketflow.inventory.dto.PageResponseDTO;
import br.com.marketflow.inventory.dto.StockMovementResponseDTO;
import br.com.marketflow.inventory.dto.StockResponseDTO;
import br.com.marketflow.inventory.entity.MovementType;
import br.com.marketflow.inventory.entity.Stock;
import br.com.marketflow.inventory.entity.StockMovement;
import br.com.marketflow.inventory.exception.StockNotFoundException;
import br.com.marketflow.inventory.repository.StockMovementRepository;
import br.com.marketflow.inventory.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;

    @Transactional
    public void createStock(Long productId) {
        if (stockRepository.existsByProductId(productId)) {
            log.info("Stock for product {} already exists. Ignoring duplicate event.", productId);

            return;
        }

        stockRepository.save(new Stock(productId));

        log.info("Stock created for product {}.", productId);
    }

    @Transactional(readOnly = true)
    public StockResponseDTO findByProductId(Long productId) {
        return stockRepository
                .findByProductId(productId)
                .map(StockResponseDTO::from)
                .orElseThrow(StockNotFoundException::new);
    }

    @Transactional
    public StockResponseDTO addEntry(Long productId, int quantity) {
        var stock = stockRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(StockNotFoundException::new);

        stock.addEntry(quantity);

        stockMovementRepository.save(new StockMovement(productId, MovementType.ENTRY, quantity));

        return StockResponseDTO.from(stock);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<StockMovementResponseDTO> findMovements(Long productId, Pageable pageable) {
        if (!stockRepository.existsByProductId(productId))
            throw new StockNotFoundException();

        var unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        var page = stockMovementRepository
                .findByProductIdOrderByCreatedAtDescIdDesc(productId, unsorted)
                .map(StockMovementResponseDTO::from);

        return PageResponseDTO.from(page);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<StockResponseDTO> findLowStock(int threshold, Pageable pageable) {
        var unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        var page = stockRepository
                .findByAvailableQuantityLessThanEqualOrderByAvailableQuantityAscProductIdAsc(threshold, unsorted)
                .map(StockResponseDTO::from);

        return PageResponseDTO.from(page);
    }

}