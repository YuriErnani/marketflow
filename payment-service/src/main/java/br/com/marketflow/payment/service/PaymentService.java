package br.com.marketflow.payment.service;

import br.com.marketflow.payment.dto.PageResponseDTO;
import br.com.marketflow.payment.dto.PaymentRequestDTO;
import br.com.marketflow.payment.dto.PaymentResponseDTO;
import br.com.marketflow.payment.entity.Payment;
import br.com.marketflow.payment.entity.PaymentStatus;
import br.com.marketflow.payment.repository.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BigDecimal approvalLimit;

    public PaymentService(PaymentRepository paymentRepository, @Value("${payment.simulation.approval-limit}") BigDecimal approvalLimit) {
        this.paymentRepository = paymentRepository;
        this.approvalLimit = approvalLimit;
    }

    public PaymentResponseDTO pay(PaymentRequestDTO request) {
        var orderId = request.orderId();

        var existing = paymentRepository.findByOrderIdAndStatus(orderId, PaymentStatus.APPROVED);

        if (existing.isPresent()) {
            log.info("Order {} is already paid. Returning the existing payment.", orderId);

            return PaymentResponseDTO.from(existing.get());
        }

        var payment = process(orderId, request.amount());

        try {
            var saved = paymentRepository.saveAndFlush(payment);

            log.info("Payment {} for order {}: {}.", saved.getId(), orderId, saved.getStatus());

            return PaymentResponseDTO.from(saved);
        } catch (DataIntegrityViolationException e) {
            log.info("Order {} was approved by a concurrent request. Returning that payment.", orderId);

            return paymentRepository
                    .findByOrderIdAndStatus(orderId, PaymentStatus.APPROVED)
                    .map(PaymentResponseDTO::from)
                    .orElseThrow(() -> e);
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> findByOrderId(Long orderId) {
        return paymentRepository
                .findByOrderIdOrderByCreatedAtDescIdDesc(orderId)
                .stream()
                .map(PaymentResponseDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<PaymentResponseDTO> findAll(Pageable pageable) {
        var unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        var page = paymentRepository
                .findAllByOrderByCreatedAtDescIdDesc(unsorted)
                .map(PaymentResponseDTO::from);

        return PageResponseDTO.from(page);
    }

    private Payment process(Long orderId, BigDecimal amount) {
        if (amount.compareTo(approvalLimit) > 0)
            return Payment.declined(orderId, amount, "Amount exceeds the approval limit of " + approvalLimit + ".");

        return Payment.approved(orderId, amount);
    }

}