package org.example.adapters.ui.dice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.domain.events.GameState;

public final class DefaultDicePresenter implements DicePresenter {
    private static final Logger log = LoggerFactory.getLogger(DefaultDicePresenter.class);

    // GameState를 ViewModel로 변환
    @Override
    public DiceViewModel present(GameState s) {
        log.info("present(): {}", s);
        int[] v = s.getDiceValues();

        String label = (v == null) ? "-" : (v[0] + " + " + v[1] + " = " + (v[0] + v[1]));
        int d1 = (v == null) ? 0 : v[0];
        int d2 = (v == null) ? 0 : v[1];

        return new DiceViewModel(label, d1, d2, s.canRoll());
    }
}


