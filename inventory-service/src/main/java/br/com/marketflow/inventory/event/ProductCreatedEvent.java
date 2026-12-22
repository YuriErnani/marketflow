package br.com.marketflow.inventory.event;

import java.time.Instant;

public record ProductCreatedEvent(

        Long productId,
        String name,
        Instant createdAt

) {}