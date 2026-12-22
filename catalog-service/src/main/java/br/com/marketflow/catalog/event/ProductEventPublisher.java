package br.com.marketflow.catalog.event;

import br.com.marketflow.catalog.config.RabbitConfiguration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProductCreated(ProductCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConfiguration.CATALOG_EXCHANGE,
                RabbitConfiguration.PRODUCT_CREATED_KEY,
                event);

        log.info("Published ProductCreated for product {}.", event.productId());
    }

}