package org.example.adapters.ui.card;

import org.example.domain.events.GameState;

public interface CardPresenter {
    CardViewModel present(GameState s);
}