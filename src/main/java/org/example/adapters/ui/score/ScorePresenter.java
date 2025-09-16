package org.example.adapters.ui.score;

import org.example.domain.events.GameState;

public interface ScorePresenter {
    ScoreViewModel present(GameState s);
}