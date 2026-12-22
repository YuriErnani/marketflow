package br.com.marketflow.inventory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockEntryRequestDTO(

        @NotNull
        @Min(1)
        @Max(10000)
        Integer quantity

) {}