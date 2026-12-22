package br.com.marketflow.catalog.event;

import java.time.Instant;

public record ProductCreatedEvent(

        Long productId,
        String name,
        Instant createdAt

) {}