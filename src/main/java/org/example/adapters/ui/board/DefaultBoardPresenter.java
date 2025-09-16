package org.example.adapters.ui.board;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.events.GameState;
import org.example.domain.model.Board;

import java.util.HashMap;

public class DefaultBoardPresenter implements BoardPresenter {
    private static final Logger log = LoggerFactory.getLogger(DefaultBoardPresenter.class);

    @Override
    public BoardViewModel present(GameState s) {
        log.debug("present()");
        System.out.println("s = " + s);

        Board b = s.board();
        if (b == null) {
            b = Board.withSinglePiece(5, 5, "P1", 2, 2);
        }

        var map = new HashMap<String, int[]>();
        b.pieces().forEach((id, p) -> {
            int[] value = {p.pos().x(), p.pos().y()};
            map.put(id, value);
        });

        return new BoardViewModel(b.width(), b.height(), map);
    }
}
