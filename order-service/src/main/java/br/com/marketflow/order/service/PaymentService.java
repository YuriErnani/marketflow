package br.com.marketflow.order.service;

import br.com.marketflow.order.client.PaymentChargeRequestDTO;
import br.com.marketflow.order.client.PaymentClient;
import br.com.marketflow.order.client.PaymentResultDTO;
import br.com.marketflow.order.exception.PaymentUnavailableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentClient paymentClient;

    public PaymentResultDTO charge(Long orderId, BigDecimal amount) {
        try {
            return paymentClient.pay(new PaymentChargeRequestDTO(orderId, amount));
        } catch (FeignException e) {
            log.error("Failed to charge order {}.", orderId, e);

            throw new PaymentUnavailableException();
        }
    }

}