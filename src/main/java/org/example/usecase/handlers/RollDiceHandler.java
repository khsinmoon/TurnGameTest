package org.example.usecase.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.events.DiceRolledEvent;
import org.example.domain.events.GameState;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.RollDiceCMD;

import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

import static org.example.usecase.commands.CommandResult.noChange;

public final class RollDiceHandler implements CommandHandler<RollDiceCMD> {
    private static final Logger log = LoggerFactory.getLogger(RollDiceHandler.class);
    private final Random rng = new SecureRandom();

    @Override
    public CommandResult handle(GameState state, RollDiceCMD cmd) {
        log.info("[Handler] 실행");

        // 규칙상 못 굴리면 무시
        if (!state.canRoll()) {
            log.info("state: {}", state);
            return noChange(state);
        }

        int d1 = rng.nextInt(6) + 1;
        int d2 = rng.nextInt(6) + 1;

        GameState newState = state.withDice(d1, d2);
        log.info("[Handler] rolled: d1:{}, d2:{} ", d1, d2);
        return new CommandResult(newState, List.of(new DiceRolledEvent(d1, d2)));
    }

    @Override
    public Class<RollDiceCMD> commandType() {
        return RollDiceCMD.class;
    }
}

