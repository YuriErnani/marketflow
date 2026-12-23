package br.com.marketflow.inventory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReservationItemDTO(

        @NotNull
        Long productId,

        @NotNull
        @Min(1)
        @Max(100)
        Integer quantity

) {}