package org.example.domain.events;

public record NetworkErrorEvent(String message) implements DomainEvent { }