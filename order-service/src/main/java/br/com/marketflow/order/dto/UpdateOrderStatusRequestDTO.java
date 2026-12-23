package br.com.marketflow.order.dto;

import br.com.marketflow.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequestDTO(

        @NotNull
        OrderStatus status

) {}