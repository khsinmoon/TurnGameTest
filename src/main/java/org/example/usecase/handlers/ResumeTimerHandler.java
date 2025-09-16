package org.example.usecase.handlers;

import org.example.adapters.ui.timer.TimerService;
import org.example.domain.events.GameState;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.ResumeTimerCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.example.usecase.commands.CommandResult.noChange;

public final class ResumeTimerHandler implements CommandHandler<ResumeTimerCMD> {
    private static final Logger log = LoggerFactory.getLogger(RollDiceHandler.class);
    private final TimerService svc;

    public ResumeTimerHandler(TimerService svc) {
        this.svc = svc;
    }

    @Override
    public CommandResult handle(GameState s, ResumeTimerCMD c) {
        log.info("[Handler] 실행");
        svc.resume();
        return noChange(s);
    }

    @Override
    public Class<ResumeTimerCMD> commandType() {
        return ResumeTimerCMD.class;
    }
}