package org.example.usecase.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.events.GameState;
import org.example.domain.events.TurnEndedEvent;
import org.example.usecase.commands.CommandResult;
import org.example.usecase.commands.EndTurnCMD;

import java.util.List;

import static org.example.domain.model.GamePhase.GAME_OVER;

public final class EndTurnHandler implements CommandHandler<EndTurnCMD> {
    private static final Logger log = LoggerFactory.getLogger(EndTurnHandler.class);

    @Override
    public CommandResult handle(GameState state, EndTurnCMD command) {
        log.info("[Handler()] 실행");
        // 게임 오버면 턴 종료 명령 무시

        if (state.phase() == GAME_OVER) {
            log.info("Game Over");
            return CommandResult.noChange(state);
        }
        if (state.players() == null) {
            log.info("Player 없음");
            return CommandResult.noChange(state);
        }

        GameState newState = state
                .withCanRoll(true) // 주사위 활성화
                .withPlayers(state.players().nextTurn()); // 다음 턴 넘김

        // 필요 시 여기서도 승리 검사 넣을 수 있지만 (보통 카드/행동 후에 체크),
        // EndTurn에서는 단순 턴 넘김만 수행.
        return new CommandResult(newState, List.of(new TurnEndedEvent()));
    }

    @Override
    public Class<EndTurnCMD> commandType() {
        return EndTurnCMD.class;
    }
}
