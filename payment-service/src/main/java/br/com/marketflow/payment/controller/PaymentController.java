package br.com.marketflow.payment.controller;

import br.com.marketflow.payment.dto.PageResponseDTO;
import br.com.marketflow.payment.dto.PaymentResponseDTO;
import br.com.marketflow.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Payments", description = "Payment history (admin only)")
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public PageResponseDTO<PaymentResponseDTO> findAll(@ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return paymentService.findAll(pageable);
    }

    @GetMapping("/orders/{orderId}")
    public List<PaymentResponseDTO> findByOrderId(@PathVariable Long orderId) {
        return paymentService.findByOrderId(orderId);
    }

}