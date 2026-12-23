package br.com.marketflow.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(

        List<CartItemResponseDTO> items,
        BigDecimal total

) {}