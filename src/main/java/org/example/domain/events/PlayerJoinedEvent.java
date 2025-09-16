package org.example.domain.events;

public record PlayerJoinedEvent(int id, String name) implements DomainEvent {
}
