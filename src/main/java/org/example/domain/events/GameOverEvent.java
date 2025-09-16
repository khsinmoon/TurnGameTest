package org.example.domain.events;

public record GameOverEvent(int winner) implements DomainEvent {
}