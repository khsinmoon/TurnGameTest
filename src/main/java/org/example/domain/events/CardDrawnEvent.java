package org.example.domain.events;

import org.example.domain.model.Card;

public record CardDrawnEvent(Card card) implements DomainEvent {
}