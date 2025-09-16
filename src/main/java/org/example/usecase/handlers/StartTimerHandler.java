package org.example.usecase.handlers;

import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.GameState;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.StartTimerCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.example.usecase.commands.CommandResult.noChange;

public final class StartTimerHandler implements CommandHandler<StartTimerCMD> {
    private static final Logger log = LoggerFactory.getLogger(StartTimerHandler.class);
    private final TimerService svc;

    public StartTimerHandler(TimerService svc) {
        this.svc = svc;
    }

    @Override
    public CommandResult handle(GameState s, StartTimerCMD c) {
        log.info("[Handler] 실행");
        svc.start(c.durationSec());
        return noChange(s);
    }

    @Override
    public Class<StartTimerCMD> commandType() {
        return StartTimerCMD.class;
    }
}