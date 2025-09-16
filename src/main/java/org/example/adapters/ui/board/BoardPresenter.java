package org.example.adapters.ui.board;

import org.example.domain.events.GameState;

public interface BoardPresenter {
    BoardViewModel present(GameState s);
}