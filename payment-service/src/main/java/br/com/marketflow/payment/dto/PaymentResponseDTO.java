package br.com.marketflow.payment.dto;

import br.com.marketflow.payment.entity.Payment;
import br.com.marketflow.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponseDTO(
        Long id,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String declineReason,
        Instant createdAt
) {

    public static PaymentResponseDTO from(Payment payment) {
        return new PaymentResponseDTO(payment.getId(), payment.getOrderId(), payment.getAmount(), payment.getStatus(), payment.getDeclineReason(), payment.getCreatedAt());
    }

}