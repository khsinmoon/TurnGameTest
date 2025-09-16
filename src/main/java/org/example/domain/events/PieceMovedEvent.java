package org.example.domain.events;


import org.example.domain.model.Position;

public record PieceMovedEvent(String pieceId, Position from, Position to) implements DomainEvent {
}