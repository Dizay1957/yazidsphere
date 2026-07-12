package com.yazidsphere.events;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(UUID eventId, String eventType, int eventVersion, Instant timestamp,
                                String correlationId, String causationId, String producer, T payload) {
    public static <T> EventEnvelope<T> create(String type, String correlationId, String producer, T payload) {
        return new EventEnvelope<>(UUID.randomUUID(), type, 1, Instant.now(), correlationId, null, producer, payload);
    }
}
