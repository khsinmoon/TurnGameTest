package org.example.usecase.handlers;

import org.example.adapters.infra.HistoryController;
import org.example.domain.events.GameState;
import org.example.domain.events.RedoneEvent;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.RedoCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class RedoHandler implements CommandHandler<RedoCMD> {
    private static final Logger log = LoggerFactory.getLogger(RedoHandler.class);
    private final HistoryController history;

    public RedoHandler(HistoryController history) {
        this.history = history;
    }

    @Override
    public CommandResult handle(GameState s, RedoCMD c) {
        log.info("[Handler] 실행");
        return new CommandResult(history.redo(), List.of(new RedoneEvent()));
    }

    @Override
    public Class<RedoCMD> commandType() {
        return RedoCMD.class;
    }
}