package org.example.domain.events;

public record TimerTickedEvent(int remainingSec, boolean running) implements DomainEvent {
}