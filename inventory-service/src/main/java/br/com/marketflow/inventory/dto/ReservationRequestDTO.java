package br.com.marketflow.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReservationRequestDTO(

        @NotNull
        Long orderId,

        @NotEmpty
        List<@Valid @NotNull ReservationItemDTO> items

) {}