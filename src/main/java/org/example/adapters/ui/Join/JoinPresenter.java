package org.example.adapters.ui.Join;

import org.example.domain.events.GameState;

public interface JoinPresenter {
    JoinViewModel present(GameState s);
}