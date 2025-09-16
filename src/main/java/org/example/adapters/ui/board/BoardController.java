package org.example.adapters.ui.board;

import org.example.domain.model.Board;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.events.GameState;
import org.example.domain.model.Position;
import org.example.usecase.bus.CommandBus;
import org.example.usecase.commands.MovePieceCMD;

import java.util.function.Supplier;

public class BoardController {
    private static final Logger log = LoggerFactory.getLogger(BoardController.class);
    private static final String playerId = "P1";

    public BoardController(BoardView view, CommandBus bus, Supplier<GameState> state) {
        view.onMoveUp(() -> {
            log.info("Move up");
            moveBy(0, -1, bus, state);
        });
        view.onMoveDown(() -> {
            log.info("Move Down");
            moveBy(0, 1, bus, state);
        });
        view.onMoveLeft(() -> {
            log.info("Move Left");
            moveBy(-1, 0, bus, state);
        });
        view.onMoveRight(() -> {
            log.info("Move Right");
            moveBy(1, 0, bus, state);
        });
    }

    private void moveBy(int dx, int dy, CommandBus bus, Supplier<GameState> state) {
        Board b = state.get().board();

        // 초기화 전: 중앙에서 시작 (5x5)
        if (b == null || b.piece(playerId) == null) {
            int x = 2;
            int y = 2;
            var to = new Position(x + dx, y + dy);

            bus.dispatch(new MovePieceCMD(playerId, to));
            return;
        }

        // 초기화 후: 기존 포지션을 받아와 이동을 추가
        Position cur = b.piece(playerId).pos();
        Position to = new Position(cur.x() + dx, cur.y() + dy);

        bus.dispatch(new MovePieceCMD(playerId, to));
    }
}
