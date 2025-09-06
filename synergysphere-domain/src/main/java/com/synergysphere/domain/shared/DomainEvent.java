package com.synergysphere.domain.shared;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base class for domain events following DDD principles
 */
public abstract class DomainEvent {
    private final UUID eventId;
    private final LocalDateTime occurredOn;
    private final UUID aggregateId;

    protected DomainEvent(UUID aggregateId) {
        this.eventId = UUID.randomUUID();
        this.occurredOn = LocalDateTime.now();
        this.aggregateId = aggregateId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public LocalDateTime getOccurredOn() {
        return occurredOn;
    }

    public UUID getAggregateId() {
        return aggregateId;
    }
}
