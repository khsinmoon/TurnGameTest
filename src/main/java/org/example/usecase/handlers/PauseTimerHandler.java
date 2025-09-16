package org.example.usecase.handlers;

import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.GameState;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.PauseTimerCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.example.usecase.commands.CommandResult.noChange;

public final class PauseTimerHandler implements CommandHandler<PauseTimerCMD> {
    private static final Logger log = LoggerFactory.getLogger(PauseTimerHandler.class);
    private final TimerService svc;

    public PauseTimerHandler(TimerService svc) {
        this.svc = svc;
    }

    @Override
    public CommandResult handle(GameState s, PauseTimerCMD c) {
        log.info("[Handler] 실행");
        svc.pause();
        return noChange(s);
    }

    @Override
    public Class<PauseTimerCMD> commandType() {
        return PauseTimerCMD.class;
    }
}