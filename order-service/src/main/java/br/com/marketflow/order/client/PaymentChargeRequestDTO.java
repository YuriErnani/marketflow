package br.com.marketflow.order.client;

import java.math.BigDecimal;

public record PaymentChargeRequestDTO(

        Long orderId,
        BigDecimal amount

) {}