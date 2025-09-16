package org.example.domain.events;

public record DiceRolledEvent(int d1, int d2) implements DomainEvent {
}
