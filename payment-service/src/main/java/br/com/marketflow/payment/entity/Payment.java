package br.com.marketflow.payment.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, updatable = false)
    private Long orderId;

    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "decline_reason", updatable = false)
    private String declineReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Payment(Long orderId, BigDecimal amount, PaymentStatus status, String declineReason) {
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.declineReason = declineReason;
        this.createdAt = Instant.now();
    }

    public static Payment approved(Long orderId, BigDecimal amount) {
        return new Payment(orderId, amount, PaymentStatus.APPROVED, null);
    }

    public static Payment declined(Long orderId, BigDecimal amount, String reason) {
        return new Payment(orderId, amount, PaymentStatus.DECLINED, reason);
    }

}