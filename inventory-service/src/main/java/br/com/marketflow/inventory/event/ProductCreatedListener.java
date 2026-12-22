package br.com.marketflow.inventory.event;

import br.com.marketflow.inventory.config.RabbitConfiguration;
import br.com.marketflow.inventory.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductCreatedListener {

    private final StockService stockService;

    @RabbitListener(queues = RabbitConfiguration.PRODUCT_CREATED_QUEUE)
    public void onProductCreated(ProductCreatedEvent event) {
        stockService.createStock(event.productId());
    }

}