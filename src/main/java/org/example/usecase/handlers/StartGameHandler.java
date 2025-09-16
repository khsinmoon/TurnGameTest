package org.example.usecase.handlers;

import org.example.domain.events.GameStartedEvent;
import org.example.domain.events.GameState;
import org.example.domain.model.GamePhase;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.StartGameCMD;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class StartGameHandler implements CommandHandler<StartGameCMD> {
    private static final Logger log = LoggerFactory.getLogger(StartGameHandler.class);

    @Override
    public CommandResult handle(GameState state, StartGameCMD cmd) {
        log.info("[Handler] 실행");
        GameState next = state
                //Todo 게임 규칙 룰을 설정하는 파일을 만들어 관리하면 좋을 듯
                .withTargetScore(100)          // 목표 점수 설정
                .withPhase(GamePhase.IN_TURN); // 페이즈 변경: IN_TURN

        return new CommandResult(next, List.of(new GameStartedEvent()));
    }

    @Override
    public Class<StartGameCMD> commandType() {
        return StartGameCMD.class;
    }
}
