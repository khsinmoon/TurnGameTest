package org.example.usecase.commands;

import org.example.domain.events.DomainEvent;
import org.example.domain.events.GameState;

import java.util.List;

// 공통 결과 타입
public record CommandResult(GameState newState, List<DomainEvent> events) {

    public static CommandResult noChange(GameState s) {
        return new CommandResult(s, List.of());
    }
}
