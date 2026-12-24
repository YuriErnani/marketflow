package br.com.marketflow.order.client;

public record PaymentResultDTO(

        Long id,
        PaymentStatus status,
        String declineReason

) {}