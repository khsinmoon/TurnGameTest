package org.example.domain.events;

public record ConnectionLostEvent(String reason) implements DomainEvent { }