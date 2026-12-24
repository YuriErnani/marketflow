package br.com.marketflow.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${payment.url}", configuration = InternalApiClientConfiguration.class)
public interface PaymentClient {

    @PostMapping("/internal/v1/payments")
    PaymentResultDTO pay(@RequestBody PaymentChargeRequestDTO request);

}