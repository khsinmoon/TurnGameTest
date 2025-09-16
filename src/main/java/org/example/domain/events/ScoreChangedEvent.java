package org.example.domain.events;

public record ScoreChangedEvent(int player, int newScore, int delta) implements DomainEvent {
}
