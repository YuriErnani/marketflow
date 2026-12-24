package br.com.marketflow.payment.controller;

import br.com.marketflow.payment.dto.PaymentRequestDTO;
import br.com.marketflow.payment.dto.PaymentResponseDTO;
import br.com.marketflow.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Internal payments", description = "Payment processing used by the order-service (requires the internal API key)")
@RestController
@RequestMapping("/internal/v1/payments")
@RequiredArgsConstructor
public class InternalPaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public PaymentResponseDTO pay(@Valid @RequestBody PaymentRequestDTO request) {
        return paymentService.pay(request);
    }

}