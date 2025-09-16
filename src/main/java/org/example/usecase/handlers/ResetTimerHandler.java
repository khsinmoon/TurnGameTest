package org.example.usecase.handlers;

import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.GameState;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.ResetTimerCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.example.usecase.commands.CommandResult.noChange;

public final class ResetTimerHandler implements CommandHandler<ResetTimerCMD> {
    private static final Logger log = LoggerFactory.getLogger(ResetTimerHandler.class);
    private final TimerService svc;

    public ResetTimerHandler(TimerService svc) {
        this.svc = svc;
    }

    @Override
    public CommandResult handle(GameState s, ResetTimerCMD c) {
        log.info("[Handler] 실행");
        svc.reset();
        return noChange(s);
    }

    @Override
    public Class<ResetTimerCMD> commandType() {
        return ResetTimerCMD.class;
    }
}