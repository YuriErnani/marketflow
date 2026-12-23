package br.com.marketflow.inventory.controller;

import br.com.marketflow.inventory.dto.PageResponseDTO;
import br.com.marketflow.inventory.dto.StockEntryRequestDTO;
import br.com.marketflow.inventory.dto.StockMovementResponseDTO;
import br.com.marketflow.inventory.dto.StockResponseDTO;
import br.com.marketflow.inventory.service.StockService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Stocks", description = "Stock balances, entries and movement history (admin only)")
@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/low")
    public PageResponseDTO<StockResponseDTO> findLowStock(@RequestParam(defaultValue = "5") @Min(0) int threshold, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return stockService.findLowStock(threshold, pageable);
    }

    @GetMapping("/{productId}")
    public StockResponseDTO findByProductId(@PathVariable Long productId) {
        return stockService.findByProductId(productId);
    }

    @PostMapping("/{productId}/entries")
    @ResponseStatus(HttpStatus.CREATED)
    public StockResponseDTO addEntry(@PathVariable Long productId,
                                     @Valid @RequestBody StockEntryRequestDTO request) {
        return stockService.addEntry(productId, request.quantity());
    }

    @GetMapping("/{productId}/movements")
    public PageResponseDTO<StockMovementResponseDTO> findMovements(@PathVariable Long productId, @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return stockService.findMovements(productId, pageable);
    }

}