package org.example.adapters.ui.dice;

import org.example.domain.events.GameState;

// GameState를 ViewModel로 변환
public interface DicePresenter {
    DiceViewModel present(GameState s);
}
