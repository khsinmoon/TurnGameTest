package org.example.usecase.handlers;

import org.example.adapters.infra.HistoryController;
import org.example.domain.events.GameState;
import org.example.domain.events.UndoneEvent;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.UndoCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class UndoHandler implements CommandHandler<UndoCMD> {
    private static final Logger log = LoggerFactory.getLogger(UndoHandler.class);
    private final HistoryController history;

    public UndoHandler(HistoryController history) {
        this.history = history;
    }

    @Override
    public CommandResult handle(GameState s, UndoCMD c) {
        log.info("[Handler] 실행");
        return new CommandResult(history.undo(), List.of(new UndoneEvent()));
    }

    @Override
    public Class<UndoCMD> commandType() {
        return UndoCMD.class;
    }
}